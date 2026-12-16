package com.dressca.applicationmodules.shopping.entity;

import java.util.UUID;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.ToString;

/**
 * 注文アイテムアセットのエンティティです。
 */
@Getter
@ToString
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class OrderItemAsset {
  private UUID id;
  @NonNull
  private String assetCode;
  @NonNull
  private UUID orderItemId;
  private OrderItem orderItem;

  private OrderItemAsset(@NonNull String assetCode, @NonNull UUID orderItemId) {
    this.assetCode = assetCode;
    this.orderItemId = orderItemId;
  }

  /**
   * 注文アイテムに紐づくアセットを作成します。
   *
   * @param assetCode アセットコード。
   * @param orderItemId 注文アイテム ID 。
   * @return 注文アイテムアセット。
   */
  public static OrderItemAsset createFor(String assetCode, UUID orderItemId) {
    return new OrderItemAsset(assetCode, orderItemId);
  }
}
