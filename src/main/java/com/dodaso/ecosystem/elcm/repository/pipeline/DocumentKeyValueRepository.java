package com.dodaso.ecosystem.elcm.repository.pipeline;

import com.dodaso.ecosystem.elcm.entity.pipeline.DocumentKeyValue;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** ADDED 2026-12-02 - reads and writes of the values kept for the Documents library filters. */
public interface DocumentKeyValueRepository extends JpaRepository<DocumentKeyValue, Long> {

  /** Deletes the rows of one document at once (a bulk delete, so rows can be inserted again in the same transaction). */
  @Modifying(flushAutomatically = true)
  @Query("delete from DocumentKeyValue kv where kv.stagedDocumentId = :id")
  int deleteAllFor(@Param("id") Long stagedDocumentId);

  /**
   * Ids of the documents whose value of one field passes a test. op is one of HAS, D_LT, D_GT, D_EQ
   * (date), N_LT, N_GT, N_EQ (number), T_CONTAINS (text contains, text is a like pattern in lower
   * case) or T_EQ (text equals, lower case). The parameters that do not belong to op are ignored,
   * so they carry any value.
   */
  @Query("select kv.stagedDocumentId from DocumentKeyValue kv where kv.fieldKey = :key and ("
      + "(:op = 'HAS' and kv.valueText is not null)"
      + " or (:op = 'D_LT' and kv.valueDate < :date)"
      + " or (:op = 'D_GT' and kv.valueDate > :date)"
      + " or (:op = 'D_EQ' and kv.valueDate = :date)"
      + " or (:op = 'N_LT' and kv.valueNumber < :number)"
      + " or (:op = 'N_GT' and kv.valueNumber > :number)"
      + " or (:op = 'N_EQ' and kv.valueNumber = :number)"
      + " or (:op = 'T_CONTAINS' and lower(kv.valueText) like :text)"
      + " or (:op = 'T_EQ' and lower(kv.valueText) = :text))")
  List<Long> findDocumentIds(@Param("key") String key, @Param("op") String op,
      @Param("date") LocalDate date, @Param("number") BigDecimal number, @Param("text") String text);

  /** The fields that have values, for the field filter drop-down. */
  @Query("select kv.fieldKey as fieldKey, max(kv.label) as label, max(kv.dataType) as dataType,"
      + " max(case when kv.critical = true then 1 else 0 end) as critical, count(kv) as total"
      + " from DocumentKeyValue kv group by kv.fieldKey order by max(kv.label)")
  List<FieldLine> findFields();

  interface FieldLine {

    String getFieldKey();

    String getLabel();

    String getDataType();

    Integer getCritical();

    Long getTotal();
  }
}
