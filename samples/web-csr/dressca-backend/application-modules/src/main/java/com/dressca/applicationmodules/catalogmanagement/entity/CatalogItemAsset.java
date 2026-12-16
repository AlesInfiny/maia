package com.dressca.applicationmodules.catalogmanagement.entity;

import java.util.UUID;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * カタログアイテムアセットのエンティティです。
 * カタログアイテムの一部として DB から復元します。
 */
@Getter
@ToString
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class CatalogItemAsset {
  private UUID id;
  private UUID catalogItemId;
  private String assetCode;
}
