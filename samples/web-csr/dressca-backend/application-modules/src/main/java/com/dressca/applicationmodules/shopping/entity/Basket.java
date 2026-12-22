package com.dressca.applicationmodules.shopping.entity;

import com.dressca.applicationmodules.shopping.valueobject.Account;
import com.dressca.applicationmodules.shopping.valueobject.AccountItem;
import com.dressca.systemcommon.util.UuidGenerator;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.ToString;

/**
 * 買い物かごの情報を表現するエンティティです。
 */
@Getter
@ToString
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class Basket {
  @NonNull
  private UUID id;
  private List<BasketItem> items = new ArrayList<>();
  @NonNull
  private UUID buyerId;

  private Basket(@NonNull UUID id, @NonNull UUID buyerId) {
    this.id = id;
    this.buyerId = buyerId;
  }

  /**
   * 購入者の買い物かごを新しく作成します。
   *
   * @param buyerId 購入者 ID 。
   * @return 空の買い物かご。
   */
  public static Basket createFor(UUID buyerId) {
    return new Basket(UuidGenerator.generate(), buyerId);
  }

  /**
   * 陳列品を追加します。
   *
   * @param displayItemId 陳列品 ID 。
   * @param unitPrice 単価。
   * @param quantity 数量。
   */
  public void addItem(UUID displayItemId, BigDecimal unitPrice, int quantity) {
    Optional<BasketItem> existingItem = this.items.stream()
        .filter(item -> item.getDisplayItemId().equals(displayItemId)).findFirst();

    existingItem.ifPresentOrElse(item -> item.addQuantity(quantity),
        () -> this.items.add(BasketItem.createFor(this.id, displayItemId, unitPrice, quantity)));
  }

  /**
   * 買い物かごに入っている陳列品の数量を変更します。
   *
   * @param displayItemId 陳列品 ID 。
   * @param quantity 変更後の数量。
   * @throws IllegalArgumentException 買い物かごに存在しない陳列品が指定された場合。
   */
  public void changeQuantity(UUID displayItemId, int quantity) {
    BasketItem target = this.items.stream()
        .filter(item -> item.getDisplayItemId().equals(displayItemId)).findFirst()
        .orElseThrow(() -> new IllegalArgumentException("指定した陳列品が買い物かごに存在しません。"));
    target.changeQuantity(quantity);
  }

  /**
   * 数量が 0 の陳列品を削除します。
   */
  public void removeEmptyItems() {
    this.items.removeIf(item -> item.getQuantity() == 0);
  }

  /**
   * 指定した ID の陳列品が買い物かごに存在するかを判定します。
   *
   * @param displayItemId 陳列品 ID 。
   * @return 買い物かごに存在する場合は true 、存在しない場合は false 。
   */
  public boolean isInDisplayItem(UUID displayItemId) {
    return this.items.stream().anyMatch(item -> item.getDisplayItemId().equals(displayItemId));
  }

  /**
   * 会計情報を取得します。
   *
   * @return 会計情報。
   */
  public Account getAccount() {
    List<AccountItem> accountItems = this.items.stream()
        .map(basketItem -> new AccountItem(basketItem.getQuantity(), basketItem.getUnitPrice()))
        .collect(Collectors.toList());
    return new Account(accountItems);
  }
}
