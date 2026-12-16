package com.dressca.applicationmodules.shopping.entity;

import java.util.UUID;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.ToString;

/**
 * 陳列品カテゴリのエンティティです。
 * 参照専用のため、 DB からの復元でのみ生成します。
 */
@Getter
@ToString
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class DisplayItemCategory {
  private UUID id;
  @NonNull
  private String name;
}
