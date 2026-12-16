package com.dressca.applicationmodules.shopping.internal.infrastructure.repository.mybatis.translator;

import com.dressca.applicationmodules.shopping.entity.Basket;
import com.dressca.applicationmodules.shopping.entity.BasketItem;
import com.dressca.applicationmodules.shopping.internal.infrastructure.repository.mybatis.generated.entity.BasketEntity;
import com.dressca.applicationmodules.shopping.internal.infrastructure.repository.mybatis.generated.entity.BasketItemEntity;
import org.springframework.beans.BeanUtils;

/**
 * 買い物コンテキストにおいて、テーブルエンティティとエンティティを相互に変換するクラスです。
 */
public class ShoppingEntityTranslator {

  /**
   * エンティティ： {@link Basket} をテーブルエンティティ： {@link BasketEntity} に変換します。
   *
   * @param basket {@link Basket} オブジェクト。
   * @return {@link BasketEntity} オブジェクト。
   */
  public static BasketEntity createBasketEntity(Basket basket) {
    BasketEntity entity = new BasketEntity();
    BeanUtils.copyProperties(basket, entity);
    return entity;
  }

  /**
   * エンティティ： {@link BasketItem} をテーブルエンティティ： {@link BasketItemEntity} に変換します。
   *
   * @param basketItem {@link BasketItem} オブジェクト。
   * @return {@link BasketItemEntity} オブジェクト。
   */
  public static BasketItemEntity createBasketItemEntity(BasketItem basketItem) {
    BasketItemEntity entity = new BasketItemEntity();
    BeanUtils.copyProperties(basketItem, entity);
    return entity;
  }
}
