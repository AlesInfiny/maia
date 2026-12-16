package com.dressca.applicationmodules.catalogmanagement.entity;

import java.util.List;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.ToString;

/**
 * カタログカテゴリのエンティティです。
 */
@Getter
@ToString
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class CatalogCategory {
  @NonNull
  private UUID id;
  @NonNull
  private String name;
  private List<CatalogItem> items = List.of();

  private CatalogCategory(@NonNull UUID id, @NonNull String name) {
    this.id = id;
    this.name = name;
  }

  /**
   * 既存のカタログカテゴリを再構築します。
   *
   * @param id カタログカテゴリ ID 。
   * @param name カタログカテゴリ名。
   * @return カタログカテゴリ。
   */
  public static CatalogCategory reconstruct(UUID id, String name) {
    return new CatalogCategory(id, name);
  }
}
