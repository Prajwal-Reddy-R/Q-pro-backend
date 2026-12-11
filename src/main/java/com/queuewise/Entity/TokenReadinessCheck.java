package com.queuewise.Entity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "token_readiness_checks")
@AllArgsConstructor
@NoArgsConstructor
public class TokenReadinessCheck {

    @Id
    private Long id;

    @Column(name = "tenant_id")
    private Long tenantId;

    @Column(name = "token_id")
    private Long tokenId;

    // Store the database ENUM value as a String for now.
    @Column(name = "readiness_status")
    private String readinessStatus;

    @Column(name = "missing_docs_json", columnDefinition = "JSON")
    private String missingDocsJson;

    @Column(name = "guidance_text")
    private String guidanceText;

    @Column(name = "checked_at")
    private LocalDateTime checkedAt;
}
