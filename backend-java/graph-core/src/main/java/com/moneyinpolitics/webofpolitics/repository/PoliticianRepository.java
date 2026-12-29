package com.moneyinpolitics.webofpolitics.repository;

import com.moneyinpolitics.webofpolitics.dto.PoliticianSummary;
import java.util.List;

/** Repository: Politician data access for search and details (Neo4j). */
public interface PoliticianRepository {
  /** Search politicians by name or constituency. */
  List<PoliticianSummary> findByPartialNameOrConstituency(String query);

  /** Get politician by unique ID. */
  PoliticianSummary findById(String id);

  /**
   * Every seeded politician, ordered by name (Story 3.3 influence rankings score all politicians,
   * not just a search page).
   */
  List<PoliticianSummary> findAll();
}
