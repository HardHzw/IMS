export function hasRole(_roles: string[]): boolean {
  return true
}

export function hasAnyRole(roles: string[]): boolean {
  return hasRole(roles)
}
