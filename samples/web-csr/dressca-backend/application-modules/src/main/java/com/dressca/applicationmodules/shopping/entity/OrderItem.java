package com.dressca.applicationmodules.shopping.entity;

import com.dressca.applicationmodules.shopping.valueobject.AccountItem;
import com.dressca.applicationmodules.shopping.valueobject.DisplayItemOrdered;
import com.dressca.systemcommon.util.UuidGenerator;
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
 * 注文アイテムのエンティティです。 注文内の各アイテム毎の詳細情報（単価や数量など）を保持します。
 */
@Getter
@ToString
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class OrderItem {
  @NonNull
  private UUID id;
  @NonNull
  private DisplayItemOrdered itemOrdered;
  @NonNull
  private BigDecimal unitPrice;
  private int quantity;
  private UUID orderId;
  private List<OrderItemAsset> assets = new ArrayList<>();
  private Order order;

  private OrderItem(@NonNull UUID id, @NonNull DisplayItemOrdered itemOrdered,
      @NonNull BigDecimal unitPrice, int quantity) {
    this.id = id;
    this.itemOrdered = itemOrdered;
    this.unitPrice = unitPrice;
    this.quantity = quantity;
  }

  /**
   * 注文する陳列品の注文アイテムを作成します。
   *
   * @param itemOrdered 注文された陳列品。
   * @param unitPrice 単価。
   * @param quantity 数量。
   * @return 注文アイテム。
   */
  public static OrderItem createFor(DisplayItemOrdered itemOrdered, BigDecimal unitPrice,
      int quantity) {
    return new OrderItem(UuidGenerator.generate(), itemOrdered, unitPrice, quantity);
  }

  /**
   * 注文アイテムのアセットリストを追加します。
   *
   * @param orderItemAssets 注文アイテムのアセットリスト。
   * @throws IllegalArgumentException orderItemAssets に null が設定された場合。
   */
  public void addAsset(List<OrderItemAsset> orderItemAssets) {
    if (orderItemAssets == null) {
      throw new IllegalArgumentException("orderItemAssets が nullです.");
    }
    this.assets.addAll(orderItemAssets);
  }

  /**
   * 注文アイテムが属する注文を設定します。
   *
   * @param orderId 注文 ID 。
   */
  void assignOrder(UUID orderId) {
    this.orderId = orderId;
  }

  /**
   * 注文アイテムの小計を計算して金額を返却します。
   *
   * @return 注文アイテムの小計額。
   */
  public BigDecimal getSubTotal() {
    return new AccountItem(this.quantity, this.unitPrice).getSubTotal();
  }
}
