package com.dodaso.ecosystem.elcm.entity.pipeline;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

/**
 * Maps to elcm.document_key_value (ADDED 2026-12-02): one value read from a document, kept in the typed
 * column that matches data_type so the Documents library can filter on it (for example term end
 * before a date, or rent above an amount). One row per document and field key. The rows of a
 * document are rebuilt from its newest extraction job whenever that job completes or a reviewer
 * saves a field; the reviewer's corrected value wins over the extracted one. The table can always be
 * rebuilt from extraction_field_result.
 */
@Entity
@Table(name = "document_key_value",
    uniqueConstraints = {@UniqueConstraint(columnNames = {"staged_document_id", "field_key"})})
@Getter
@Setter
public class DocumentKeyValue implements Serializable {

  private static final long serialVersionUID = 1L;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id")
  private Long id;

  /** staged_document.id, kept as a plain number (no foreign key, like critical_date_task). */
  @Column(name = "staged_document_id", nullable = false)
  private Long stagedDocumentId;

  @Column(name = "job_id", nullable = false)
  private Long jobId;

  @Column(name = "field_key", nullable = false, length = 100)
  private String fieldKey;

  @Column(name = "label", nullable = false, length = 150)
  private String label;

  /** STRING, NUMBER, DATE or BOOLEAN (lkp_field_data_type code). */
  @Column(name = "data_type", nullable = false, length = 20)
  private String dataType;

  @Column(name = "value_text", length = 2000)
  private String valueText;

  @Column(name = "value_number", precision = 24, scale = 6)
  private BigDecimal valueNumber;

  @Column(name = "value_date")
  private LocalDate valueDate;

  @Column(name = "value_boolean")
  private Boolean valueBoolean;

  @Column(name = "is_critical", nullable = false)
  private Boolean critical = false;

  @Column(name = "is_verified", nullable = false)
  private Boolean verified = false;

  @Column(name = "source_field_result_id")
  private Long sourceFieldResultId;

  @Column(name = "updated_at", nullable = false)
  private LocalDateTime updatedAt;
}
