package com.dressca.applicationmodules.shopping.entity;

import java.util.UUID;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.ToString;

/**
 * 陳列品アセットのエンティティです。
 * 参照専用のため、 DB からの復元でのみ生成します。
 */
@Getter
@ToString
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class DisplayItemAsset {
  private UUID id;
  private UUID displayItemId;
  @NonNull
  private String assetCode;
}
