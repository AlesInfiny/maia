package com.dressca.applicationmodules.shopping.entity;

import com.dressca.applicationmodules.shopping.valueobject.Account;
import com.dressca.applicationmodules.shopping.valueobject.AccountItem;
import com.dressca.applicationmodules.shopping.valueobject.ShipTo;
import com.dressca.systemcommon.util.UuidGenerator;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.ToString;

/**
 * 注文のエンティティです。
 */
@Getter
@ToString
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class Order {
  @NonNull
  private UUID id;
  private List<OrderItem> orderItems = new ArrayList<>();
  private Account account;
  @NonNull
  private UUID buyerId;
  private LocalDateTime orderDate = LocalDateTime.now();
  private ShipTo shipToAddress;
  private double consumptionTaxRate;
  private BigDecimal totalItemsPrice;
  private BigDecimal deliveryCharge;
  private BigDecimal consumptionTax;
  private BigDecimal totalPrice;

  private Order(@NonNull UUID id, @NonNull UUID buyerId, ShipTo shipToAddress,
      @NonNull List<OrderItem> orderItems) {
    this.id = id;
    this.buyerId = buyerId;
    this.shipToAddress = shipToAddress == null ? null
        : new ShipTo(shipToAddress.getFullName(), shipToAddress.getAddress());
    this.orderItems = new ArrayList<>(orderItems);
    this.orderItems.forEach(item -> item.assignOrder(this.id));
    this.account = new Account(this.orderItems.stream()
        .map(item -> new AccountItem(item.getQuantity(), item.getUnitPrice()))
        .collect(Collectors.toList()));
    this.consumptionTaxRate = Account.CONSUMPTION_TAX_RATE;
    this.totalItemsPrice = this.account.getItemTotalPrice();
    this.deliveryCharge = this.account.getDeliveryCharge();
    this.consumptionTax = this.account.getConsumptionTax();
    this.totalPrice = this.account.getTotalPrice();
  }

  /**
   * 注文を確定します。合計金額や送料、消費税は、注文アイテムから計算します。
   *
   * @param buyerId 購入者 ID 。
   * @param shipToAddress お届け先。
   * @param orderItems 注文アイテムのリスト。
   * @return 確定した注文。
   */
  public static Order place(UUID buyerId, ShipTo shipToAddress, List<OrderItem> orderItems) {
    return new Order(UuidGenerator.generate(), buyerId, shipToAddress, orderItems);
  }
}
