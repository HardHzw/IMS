package com.inventory.entity;

import javax.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "approval_nodes")
@Data
public class ApprovalNode {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "approval_id", nullable = false)
    private Long approvalId;

    @Column(name = "approver_id", nullable = false)
    private Long approverId;

    @Column(nullable = false)
    private Integer level;

    @Column(length = 30)
    private String status = "PENDING";

    @Column(length = 500)
    private String comment;

    @Column(name = "action_at")
    private LocalDateTime actionAt;
}
