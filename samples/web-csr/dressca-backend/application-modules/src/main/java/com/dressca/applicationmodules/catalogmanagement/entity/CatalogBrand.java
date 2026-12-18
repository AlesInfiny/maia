package com.dressca.applicationmodules.catalogmanagement.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.ToString;

/**
 * カタログブランドのエンティティです。 カタログアイテムの製造元や企画元に基づいて定義されるブランドを表現します。
 */
@Getter
@ToString
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class CatalogBrand {
  @NonNull
  private UUID id;
  @NonNull
  private String name;
  private List<CatalogItem> items = new ArrayList<>();

  private CatalogBrand(@NonNull UUID id, @NonNull String name) {
    this.id = id;
    this.name = name;
  }

  /**
   * 既存のカタログブランドを再構築します。
   *
   * @param id カタログブランド ID 。
   * @param name カタログブランド名。
   * @return カタログブランド。
   */
  public static CatalogBrand reconstruct(UUID id, String name) {
    return new CatalogBrand(id, name);
  }
}
