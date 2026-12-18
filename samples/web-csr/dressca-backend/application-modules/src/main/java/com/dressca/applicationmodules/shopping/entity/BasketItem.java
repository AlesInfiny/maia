package com.dressca.applicationmodules.shopping.entity;

import com.dressca.applicationmodules.shopping.valueobject.AccountItem;
import com.dressca.systemcommon.util.UuidGenerator;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.ToString;

/**
 * 買い物かごアイテムのエンティティです。
 */
@Getter
@ToString
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class BasketItem {
  @NonNull
  private UUID id;
  @NonNull
  private UUID basketId;
  @NonNull
  private UUID displayItemId;
  @NonNull
  private BigDecimal unitPrice;
  private int quantity;

  private BasketItem(@NonNull UUID id, @NonNull UUID basketId, @NonNull UUID displayItemId,
      @NonNull BigDecimal unitPrice, int quantity) {
    this.id = id;
    this.basketId = basketId;
    this.displayItemId = displayItemId;
    this.unitPrice = unitPrice;
    this.quantity = quantity;
  }

  /**
   * 買い物かごに追加する買い物かごアイテムを作成します。
   *
   * @param basketId 追加先の買い物かご ID 。
   * @param displayItemId 陳列品 ID 。
   * @param unitPrice 単価。
   * @param quantity 数量。
   * @return 買い物かごアイテム。
   */
  static BasketItem createFor(UUID basketId, UUID displayItemId, BigDecimal unitPrice,
      int quantity) {
    return new BasketItem(UuidGenerator.generate(), basketId, displayItemId, unitPrice, quantity);
  }

  /**
   * 買い物かごアイテムの数量を追加します。
   *
   * @param quantity 数量。
   */
  void addQuantity(int quantity) {
    changeQuantity(this.quantity + quantity);
  }

  /**
   * 買い物かごアイテムの数量を変更します。
   *
   * @param quantity 変更後の数量。
   */
  void changeQuantity(int quantity) {
    this.quantity = quantity;
  }

  /**
   * 買い物かごアイテムの小計金額を取得します。この計算結果には、消費税や送料は含まれません。
   *
   * @return 買い物かごアイテムの小計金額。
   */
  public BigDecimal getSubtotal() {
    return new AccountItem(this.quantity, this.unitPrice).getSubTotal();
  }
}
