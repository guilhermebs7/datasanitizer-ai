package com.portfolio.datasanitizer.audit;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "audit_record")
public class Audit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoOperacao tipo;

    @Column(name = "texto_original", nullable = false, length = 4000)
    private String textoOriginal;

    @Column(name = "json_gerado", length = 8000)
    private String jsonGerado;

    @Column(name = "latency_ms", nullable = false)
    private long latencyMs;

    @Column(nullable = false, length = 100)
    private String modelo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AuditStatus status;

    @Column(name = "mensagem_erro", length = 500)
    private String mensagemErro;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected Audit() {
        // exigido pelo JPA
    }
    public Audit(TipoOperacao tipo, String textoOriginal, String jsonGerado, long latencyMs,
                       String modelo, AuditStatus status, String mensagemErro) {
        this.tipo = tipo;
        this.textoOriginal = textoOriginal;
        this.jsonGerado = jsonGerado;
        this.latencyMs = latencyMs;
        this.modelo = modelo;
        this.status = status;
        this.mensagemErro = mensagemErro;
    }

    public Long getId() { return id; }
    public TipoOperacao getTipo() { return tipo; }
    public String getTextoOriginal() { return textoOriginal; }
    public String getJsonGerado() { return jsonGerado; }
    public long getLatencyMs() { return latencyMs; }
    public String getModelo() { return modelo; }
    public AuditStatus getStatus() { return status; }
    public String getMensagemErro() { return mensagemErro; }
    public Instant getCreatedAt() { return createdAt; }

}
