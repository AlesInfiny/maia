package com.dressca.applicationmodules.shopping.entity;

import java.math.BigDecimal;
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
 * 陳列品のエンティティです。
 * 参照専用のため、 DB からの復元でのみ生成します。
 */
@Getter
@ToString
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class DisplayItem {
  private UUID id;
  private List<DisplayItemAsset> assets = new ArrayList<>();
  @NonNull
  private String name;
  @NonNull
  private String description;
  @NonNull
  private BigDecimal price;
  @NonNull
  private String productCode;
  private UUID displayItemCategoryId;
  private UUID displayItemBrandId;
  private boolean isDeleted;
}
