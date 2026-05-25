# Spring Boot 项目安全实践指南

> 覆盖配置管理与用户数据保护两个核心安全领域的实现方案。
> 技术栈：Java 17+ / Spring Boot 3.x / Spring Security / JPA

---

## 一、配置管理：密钥、密码、API Key 的安全存储

### 1.1 核心原则

- 密钥**绝不**硬编码在代码中
- 密钥**绝不**提交到 Git 仓库
- 不同环境使用不同的密钥值
- 生产环境密钥应有轮换机制

### 1.2 本地开发：`.env` 文件 + Spring 读取

在项目根目录创建 `.env` 文件（**必须加入 .gitignore**）:

```bash
# .env（仅供本地开发，不提交到 Git）
DB_PASSWORD=my_local_db_password
JWT_SECRET=a1b2c3d4e5f6-local-dev-only
REDIS_PASSWORD=redis_local_123
SMTP_PASSWORD=mail_server_password
ALIYUN_ACCESS_KEY_ID=LTAI5txxxx
ALIYUN_ACCESS_KEY_SECRET=xxxxxxxxxxxxxxx
```

`application.yml` 中引用占位符：

```yaml
# src/main/resources/application.yml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/mydb
    username: app_user
    password: ${DB_PASSWORD}              # 从环境变量读取

  data:
    redis:
      password: ${REDIS_PASSWORD:}        # 冒号后是默认值（若无则空）

app:
  jwt:
    secret: ${JWT_SECRET}                 # 必须提供，否则启动失败
    expiration-ms: 3600000

  aliyun:
    access-key-id: ${ALIYUN_ACCESS_KEY_ID}
    access-key-secret: ${ALIYUN_ACCESS_KEY_SECRET}
```

让 IDE 和本地启动命令能加载 `.env` 文件。以下三选一：

**方案 A** — 使用 `spring-dotenv`（推荐，零代码）：

```xml
<!-- pom.xml -->
<dependency>
    <groupId>me.paulschwarz</groupId>
    <artifactId>spring-dotenv</artifactId>
    <version>4.0.0</version>
</dependency>
```

启动时 `.env` 自动加载，无需额外配置。

**方案 B** — IDEA 内置支持：Run Configuration → Environment Variables → 粘贴 `.env` 内容（IDEA Ultimate 支持 EnvFile 插件直接读取 `.env` 文件）。

**方案 C** — 手动 export（Mac/Linux）：

```bash
set -a && source .env && set +a && mvn spring-boot:run
```

### 1.3 容器化部署：Docker 环境变量注入

```yaml
# docker-compose.yml
services:
  app:
    image: myapp:latest
    ports:
      - "8080:8080"
    environment:
      # 从这里注入，不写死值，真正的值从宿主机环境变量传递
      - DB_PASSWORD=${DB_PASSWORD}
      - JWT_SECRET=${JWT_SECRET}
      - REDIS_PASSWORD=${REDIS_PASSWORD}
    # 或者用 env_file 指向一个不上传 Git 的文件
    env_file:
      - .env.production    # 该文件在服务器上手动创建，.gitignore 已排除
```

在 CI/CD 平台（GitHub Actions 示例）：

```yaml
# .github/workflows/deploy.yml
env:
  DB_PASSWORD: ${{ secrets.DB_PASSWORD }}   # 从 GitHub Secrets 读取
  JWT_SECRET: ${{ secrets.JWT_SECRET }}
```

### 1.4 生产环境：密钥管理服务（高级方案）

当服务规模变大、需要密钥轮换、审计时，避免用简单的环境变量，改用专门的密钥管理服务：

```java
// 使用 Spring Cloud Vault 或 AWS Secrets Manager

// ===== 方案 1: HashiCorp Vault =====
// pom.xml 引入:
// spring-cloud-starter-vault-config

// bootstrap.yml
spring:
  cloud:
    vault:
      host: vault.internal.example.com
      port: 8200
      scheme: https
      authentication: APPROLE
      app-role:
        role-id: ${VAULT_ROLE_ID}
        secret-id: ${VAULT_SECRET_ID}

// 使用：像普通属性一样注入
@Value("${database.password}")
private String dbPassword;   // 值从 Vault 中拉取，会自动刷新


// ===== 方案 2: AWS Secrets Manager =====
// pom.xml:
// spring-cloud-starter-aws-secrets-manager-config

// application.yml
spring:
  config:
    import: aws-secretsmanager:/secret/myapp/production

// AWS 上创建 secret 名为 /secret/myapp/production，JSON 格式:
// {"db.password": "xxx", "jwt.secret": "xxx", "api.key": "xxx"}

// 使用时完全无感知，Spring 会自动解析
@Value("${db.password}")
private String dbPassword;
```

### 1.5 代码中读取密钥：配置类封装

```java
// 将散落的 @Value 集中管理，方便切换密钥来源
@Configuration
@ConfigurationProperties(prefix = "app")
public class AppSecurityProperties {

    private final Jwt jwt = new Jwt();
    private final Aliyun aliyun = new Aliyun();

    @Data
    public static class Jwt {
        private String secret;        // 来自 ${app.jwt.secret}
        private long expirationMs;    // 来自 ${app.jwt.expiration-ms}
    }

    @Data
    public static class Aliyun {
        private String accessKeyId;
        private String accessKeySecret;
    }

    // getters
    public Jwt getJwt() { return jwt; }
    public Aliyun getAliyun() { return aliyun; }
}
```

```java
// 使用处：
@Service
public class JwtTokenProvider {

    private final AppSecurityProperties properties;

    public JwtTokenProvider(AppSecurityProperties properties) {
        this.properties = properties;
    }

    public String generateToken(UserDetails user) {
        String secret = properties.getJwt().getSecret();  // 统一从这里读
        long expiration = properties.getJwt().getExpirationMs();
        // ...
    }
}
```

### 1.6 密钥轮换策略

```java
// 多密钥兼容期 — 允许新旧密钥共存一段时间
app:
  jwt:
    current-secret: ${JWT_SECRET_V2}       # 签发新 token 用
    legacy-secrets: ${JWT_LEGACY:}         # 校验旧 token 用，逗号分隔
```

```java
public boolean validateToken(String token) {
    // 先用当前密钥验证
    if (tryValidate(token, properties.getJwt().getCurrentSecret())) {
        return true;
    }
    // 再尝试旧密钥（兼容过渡期）
    String[] legacy = properties.getJwt().getLegacySecrets();
    if (legacy != null) {
        for (String secret : legacy) {
            if (tryValidate(token, secret)) return true;
        }
    }
    return false;
}
```

---

## 二、用户数据保护：HTTPS、JWT 鉴权、密码哈希、AES 加密

### 2.1 传输层：HTTPS 全站启用

#### 本地开发

```yaml
# application-dev.yml
server:
  ssl:
    key-store: classpath:keystore/localhost.p12   # 自签名证书仅开发用
    key-store-password: changeit
    key-store-type: PKCS12
```

生成自签名证书：

```bash
keytool -genkeypair -alias localhost \
  -keyalg RSA -keysize 2048 -storetype PKCS12 \
  -keystore src/main/resources/keystore/localhost.p12 \
  -validity 365 -storepass changeit
```

#### 生产环境：在反向代理层做 TLS 终止（推荐）

生产环境通常不在 Spring Boot 应用层直接配 HTTPS，而是在 Nginx / 云负载均衡层终止 TLS，应用内部走 HTTP。

```nginx
# Nginx 配置
server {
    listen 443 ssl http2;
    server_name api.example.com;

    ssl_certificate     /etc/ssl/certs/fullchain.pem;  # Let's Encrypt / 云服务商
    ssl_certificate_key /etc/ssl/private/privkey.pem;
    ssl_protocols TLSv1.2 TLSv1.3;
    ssl_ciphers HIGH:!aNULL:!MD5;

    # HSTS：告诉浏览器永远用 HTTPS 访问
    add_header Strict-Transport-Security "max-age=63072000; includeSubDomains; preload" always;

    location / {
        proxy_pass http://localhost:8080;
        proxy_set_header X-Forwarded-Proto $scheme;   # 告诉 Spring Boot 原始协议
    }
}
```

Spring Boot 端识别反向代理的协议头：

```yaml
# application.yml
server:
  forward-headers-strategy: native
  tomcat:
    remoteip:
      protocol-header: X-Forwarded-Proto
```

强制 HTTPS 跳转的 Security 配置：

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // 强制 HTTPS
            .requiresChannel(channel ->
                channel.anyRequest().requiresSecure()
            )
            // ... 其余配置
            ;
        return http.build();
    }
}
```

### 2.2 API 鉴权：JWT 完整实现

#### 依赖

```xml
<!-- pom.xml -->
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.12.5</version>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-impl</artifactId>
    <version>0.12.5</version>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-jackson</artifactId>
    <version>0.12.5</version>
    <scope>runtime</scope>
</dependency>
```

#### Token 生成器

```java
@Component
public class JwtTokenProvider {

    private final SecretKey key;
    private final long accessExpirationMs;
    private final long refreshExpirationMs;

    public JwtTokenProvider(AppSecurityProperties props) {
        // 密钥至少 256 位（HMAC-SHA256 要求）
        byte[] keyBytes = props.getJwt().getSecret().getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            throw new IllegalArgumentException("JWT secret must be at least 256 bits");
        }
        this.key = Keys.hmacShaKeyFor(keyBytes);
        this.accessExpirationMs = props.getJwt().getExpirationMs();        // 15 分钟
        this.refreshExpirationMs = props.getJwt().getRefreshExpirationMs(); // 7 天
    }

    // === Access Token（短期，15 分钟）===
    public String createAccessToken(Long userId, String username, Collection<String> roles) {
        Date now = new Date();
        return Jwts.builder()
            .subject(String.valueOf(userId))
            .claim("username", username)
            .claim("roles", roles)
            .issuedAt(now)
            .expiration(new Date(now.getTime() + accessExpirationMs))
            .signWith(key)
            .compact();
    }

    // === Refresh Token（长期，7 天）===
    public String createRefreshToken(Long userId) {
        Date now = new Date();
        return Jwts.builder()
            .subject(String.valueOf(userId))
            .claim("type", "refresh")                    // 区分 token 类型
            .issuedAt(now)
            .expiration(new Date(now.getTime() + refreshExpirationMs))
            .signWith(key)
            .compact();
    }

    // === 验证 Token ===
    public boolean validateToken(String token) {
        try {
            Jwts.parser().verifyWith(key).build()
                .parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            // 记录日志但不要泄露 token 内容到日志
            log.warn("Invalid JWT: {}", e.getMessage());
            return false;
        }
    }

    // === 从 Token 中提取信息 ===
    public Long getUserId(String token) {
        Claims claims = Jwts.parser().verifyWith(key).build()
            .parseSignedClaims(token)
            .getPayload();
        return Long.valueOf(claims.getSubject());
    }
}
```

#### JWT 认证过滤器

```java
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider tokenProvider;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain) throws ServletException, IOException {

        String token = extractToken(request);

        if (token != null && tokenProvider.validateToken(token)) {
            Long userId = tokenProvider.getUserId(token);
            // 构造 Authentication 对象，后续 @PreAuthorize 等注解能正常使用
            UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(userId, null, List.of());
            auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(auth);
        }

        chain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }
}
```

#### 登录接口 — 返回 httpOnly Cookie

```java
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final JwtTokenProvider tokenProvider;
    private final AuthenticationManager authenticationManager;

    @PostMapping("/login")
    public ResponseEntity<Void> login(@RequestBody @Valid LoginRequest request,
                                       HttpServletResponse response) {
        // 验证用户名密码
        Authentication auth = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.username(), request.password()));

        UserDetails user = (UserDetails) auth.getPrincipal();
        Long userId = user.getId(); // UserDetails 自定义实现返回 userId

        // 生成 token
        String accessToken = tokenProvider.createAccessToken(userId, user.getUsername(), roles);
        String refreshToken = tokenProvider.createRefreshToken(userId);

        // Access Token — 设为 httpOnly, Secure, SameSite=Strict Cookie
        setCookie(response, "access_token", accessToken,
            tokenProvider.getAccessExpirationSeconds(), true);

        // Refresh Token — 路径限制为 /api/auth/refresh
        setCookie(response, "refresh_token", refreshToken,
            tokenProvider.getRefreshExpirationSeconds(), true, "/api/auth/refresh");

        return ResponseEntity.ok().build();
    }

    @PostMapping("/refresh")
    public ResponseEntity<Void> refresh(@CookieValue("refresh_token") String refreshToken,
                                         HttpServletResponse response) {
        if (!tokenProvider.validateToken(refreshToken)) {
            return ResponseEntity.status(401).build();
        }
        Long userId = tokenProvider.getUserId(refreshToken);
        // 生成新的 access token（refresh token 不换）
        String newAccess = tokenProvider.createAccessToken(userId, /*...*/);
        setCookie(response, "access_token", newAccess, /*...*/);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletResponse response) {
        // 清除 cookie
        setCookie(response, "access_token", "", 0, true);
        setCookie(response, "refresh_token", "", 0, true);
        return ResponseEntity.ok().build();
    }

    private void setCookie(HttpServletResponse response,
                           String name, String value,
                           int maxAgeSeconds, boolean httpOnly) {
        setCookie(response, name, value, maxAgeSeconds, httpOnly, "/");
    }

    private void setCookie(HttpServletResponse response,
                           String name, String value,
                           int maxAgeSeconds, boolean httpOnly, String path) {
        ResponseCookie cookie = ResponseCookie.from(name, value)
            .httpOnly(httpOnly)        // JS 不可读取，防 XSS 窃取
            .secure(true)              // 仅 HTTPS 传输
            .sameSite("Strict")        // 防 CSRF
            .path(path)
            .maxAge(maxAgeSeconds)
            .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
```

> **为什么不把 JWT 放 localStorage？** localStorage 可以被页面上的任何 JS 读取，一旦存在 XSS 漏洞，攻击者可以直接偷走 token。httpOnly Cookie 无法被 JS 访问，配合 SameSite 和 CSRF 防护，安全性更高。

#### 配置过滤器链

```java
@Bean
public SecurityFilterChain filterChain(HttpSecurity http,
                                        JwtAuthenticationFilter jwtFilter) throws Exception {
    http
        .csrf(AbstractHttpConfigurer::disable)         // REST API 通常关闭 CSRF
        .sessionManagement(sm -> sm.sessionCreationPolicy(STATELESS)) // JWT 无需 session
        .authorizeHttpRequests(auth -> auth
            .antMatchers("/api/auth/login", "/api/auth/refresh").permitAll()
            .antMatchers("/api/admin/**").hasRole("ADMIN")
            .anyRequest().authenticated()
        )
        .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

    return http.build();
}
```

### 2.3 密码哈希：使用 BCrypt / Argon2

#### BCrypt（最常见的方案）

```java
@Configuration
public class PasswordEncoderConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        // strength = 12，约 0.25 秒一次哈希，兼顾安全与性能
        // 生产环境建议 12-14
        return new BCryptPasswordEncoder(12);
    }
}
```

```java
@Service
public class UserService {

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    // 注册时哈希存储
    public User register(String username, String rawPassword) {
        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));  // $2a$12$...
        return userRepository.save(user);
    }

    // 登录时验证
    public boolean verifyPassword(String rawPassword, String storedHash) {
        return passwordEncoder.matches(rawPassword, storedHash);
    }
}
```

#### Argon2（更现代的方案）

```xml
<!-- Argon2 需要额外依赖 -->
<dependency>
    <groupId>org.bouncycastle</groupId>
    <artifactId>bcprov-jdk18on</artifactId>
    <version>1.78</version>
</dependency>
```

```java
@Bean
public PasswordEncoder passwordEncoder() {
    // Argon2id: 64000 次迭代, 16MB 内存, 1 个并行线程
    return new Argon2PasswordEncoder(16, 64, 1, 16, 1_000);
    // 返回的格式: $argon2id$v=19$m=16384,t=64,p=1$salt$hash
}

// BCryptPasswordEncoder 换成 Argon2PasswordEncoder 后，
// register() 和 verifyPassword() 无需改动，
// encode() 和 matches() 接口完全兼容。
```

#### 密码强度校验

```java
// 注册前先校验密码强度
public void validatePasswordStrength(String password) {
    if (password.length() < 10) {
        throw new WeakPasswordException("密码至少 10 位");
    }
    if (!password.matches(".*[A-Z].*")) {
        throw new WeakPasswordException("必须包含大写字母");
    }
    if (!password.matches(".*[a-z].*")) {
        throw new WeakPasswordException("必须包含小写字母");
    }
    if (!password.matches(".*\\d.*")) {
        throw new WeakPasswordException("必须包含数字");
    }
    if (!password.matches(".*[!@#$%^&*()].*")) {
        throw new WeakPasswordException("必须包含特殊字符");
    }
    // 检查常见弱密码
    Set<String> commonPasswords = Set.of("Password123!", "Admin@123", "Qwerty@123");
    if (commonPasswords.contains(password)) {
        throw new WeakPasswordException("密码过于常见，请更换");
    }
}
```

### 2.4 敏感字段 AES 加密：身份证号、银行卡号等

敏感数据在数据库中不应明文存储。实现一个 JPA 的 `AttributeConverter`，让加解密对业务代码透明。

#### AES 加密工具类

```java
@Component
public class AesEncryptionUtil {

    private final SecretKey key;

    /**
     * 密钥从配置中读取（16 字节 = AES-128, 32 字节 = AES-256）
     * 这个密钥本身通过 1.4 节的密钥管理服务保护
     */
    public AesEncryptionUtil(@Value("${app.encryption.aes-key}") String base64Key) {
        byte[] keyBytes = Base64.getDecoder().decode(base64Key);
        if (keyBytes.length != 16 && keyBytes.length != 32) {
            throw new IllegalArgumentException("AES key must be 16 or 32 bytes");
        }
        this.key = new SecretKeySpec(keyBytes, "AES");
    }

    public String encrypt(String plainText) {
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            byte[] iv = new byte[12];  // GCM 推荐 IV 长度 12 字节
            SecureRandom.getInstanceStrong().nextBytes(iv);
            GCMParameterSpec spec = new GCMParameterSpec(128, iv);

            cipher.init(Cipher.ENCRYPT_MODE, key, spec);
            byte[] cipherText = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

            // IV（12字节） + 密文 → Base64 编码存储
            ByteBuffer buffer = ByteBuffer.allocate(iv.length + cipherText.length);
            buffer.put(iv);
            buffer.put(cipherText);
            return Base64.getEncoder().encodeToString(buffer.array());

        } catch (GeneralSecurityException e) {
            throw new EncryptionException("Encryption failed", e);
        }
    }

    public String decrypt(String encryptedBase64) {
        try {
            byte[] data = Base64.getDecoder().decode(encryptedBase64);
            ByteBuffer buffer = ByteBuffer.wrap(data);

            byte[] iv = new byte[12];
            buffer.get(iv);
            byte[] cipherText = new byte[buffer.remaining()];
            buffer.get(cipherText);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(128, iv));
            return new String(cipher.doFinal(cipherText), StandardCharsets.UTF_8);

        } catch (GeneralSecurityException e) {
            throw new EncryptionException("Decryption failed", e);
        }
    }
}
```

#### JPA AttributeConverter — 透明加解密

```java
@Converter
public class AesEncryptionConverter implements AttributeConverter<String, String> {

    // 由于 Spring 管理的 Bean 不能直接注入到 JPA Converter，
    // 用静态持有者模式桥接
    private static AesEncryptionUtil aesUtil;

    public static void setAesUtil(AesEncryptionUtil util) {
        aesUtil = util;
    }

    @Override
    public String convertToDatabaseColumn(String plainText) {
        if (plainText == null) return null;
        return aesUtil.encrypt(plainText);
    }

    @Override
    public String convertToEntityAttribute(String dbData) {
        if (dbData == null) return null;
        return aesUtil.decrypt(dbData);
    }
}
```

```java
// 启动时注入
@Component
public class AesConverterInitializer {

    public AesConverterInitializer(AesEncryptionUtil aesUtil) {
        AesEncryptionConverter.setAesUtil(aesUtil);
    }
}
```

#### 实体类使用

```java
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;

    // 密码用 bcrypt/argon2 哈希（单向）
    private String passwordHash;

    // === 敏感字段：存进数据库时自动 AES 加密 ===
    @Convert(converter = AesEncryptionConverter.class)
    @Column(length = 500)   // 加密后长度会增加，留足空间
    private String idCardNumber;    // 身份证号，数据库中存密文

    @Convert(converter = AesEncryptionConverter.class)
    @Column(length = 500)
    private String bankCardNumber;  // 银行卡号

    @Convert(converter = AesEncryptionConverter.class)
    @Column(length = 500)
    private String realName;        // 真实姓名

    // 普通字段不需要加密
    private String nickname;

    // getters/setters ...
}
```

#### 数据库查询注意事项

加密字段不能用普通 `WHERE` 查询，因为同一明文每次加密后密文都不同（IV 随机）。如需精确匹配（如按身份证号查找），使用哈希辅助列：

```java
@Entity
public class User {
    // ...

    // 加密存储（可解密）
    @Convert(converter = AesEncryptionConverter.class)
    private String idCardNumber;

    // 哈希辅助列（仅用于查找，不可解密）
    private String idCardNumberHash;

    // setter 中同时设置哈希
    public void setIdCardNumber(String number) {
        this.idCardNumber = number;
        this.idCardNumberHash = DigestUtils.sha256Hex(number);
    }
}
```

```java
// 查询时用哈希列
public Optional<User> findByIdCardNumber(String idCardNumber) {
    String hash = DigestUtils.sha256Hex(idCardNumber);
    List<User> results = entityManager.createQuery(
        "SELECT u FROM User u WHERE u.idCardNumberHash = :hash", User.class)
        .setParameter("hash", hash)
        .getResultList();

    // 仍需二次确认（哈希碰撞的理论风险，加解密校验）
    return results.stream()
        .filter(u -> idCardNumber.equals(u.getIdCardNumber()))
        .findFirst();
}
```

---

## 三、速查清单

配置管理方面，确认 `.env` 已在 `.gitignore` 中、所有密钥通过环境变量或密钥管理服务注入、不同环境使用不同的密钥值、无任何密钥字符串出现在代码或配置文件中、密钥轮换方案已留好接口。

用户数据保护方面，确认全站启用 HTTPS（反向代理层或应用层）、HSTS 头已设置、JWT 通过 httpOnly + Secure + SameSite Cookie 传输、Access Token 有效期不超过 15 分钟且有 Refresh Token 机制、密码使用 BCrypt(12+) 或 Argon2 哈希存储、身份证/银行卡等敏感字段使用 AES-GCM 加密入库、加密字段查询使用哈希辅助列、日志中已脱敏处理个人信息。

---

## 四、密钥生成命令速查

```bash
# 生成 JWT 密钥（256 位 / 32 字节）
openssl rand -base64 32

# 生成 AES-256 密钥
openssl rand -base64 32

# 查看密钥长度（确保 32 字节 = 256 位）
echo -n "your-base64-string" | base64 -d | wc -c
```
