package com.dressca.applicationmodules.catalogmanagement.internal.infrastructure.repository.mybatis.translator;

import com.dressca.applicationmodules.catalogmanagement.entity.CatalogBrand;
import com.dressca.applicationmodules.catalogmanagement.entity.CatalogCategory;
import com.dressca.applicationmodules.catalogmanagement.entity.CatalogItem;
import com.dressca.applicationmodules.catalogmanagement.internal.infrastructure.repository.mybatis.generated.entity.CatalogBrandEntity;
import com.dressca.applicationmodules.catalogmanagement.internal.infrastructure.repository.mybatis.generated.entity.CatalogCategoryEntity;
import com.dressca.applicationmodules.catalogmanagement.internal.infrastructure.repository.mybatis.generated.entity.CatalogItemEntity;
import org.springframework.beans.BeanUtils;

/**
 * カタログ管理コンテキストにおいて、テーブルエンティティとエンティティを相互に変換するクラスです。
 */
public class CatalogEntityTranslator {

  /**
   * テーブルエンティティ： {@link CatalogBrandEntity} をエンティティ：{@link CatalogBrand} に変換します。
   *
   * @param entity {@link CatalogBrandEntity} オブジェクト。
   * @return {@link CatalogBrand} オブジェクト。
   */
  public static CatalogBrand catalogBrandEntityTranslate(CatalogBrandEntity entity) {
    return CatalogBrand.reconstruct(entity.getId(), entity.getName());
  }

  /**
   * テーブルエンティティ： {@link CatalogCategoryEntity} をエンティティ： {@link CatalogCategory} に変換します。
   *
   * @param entity {@link CatalogCategoryEntity} オブジェクト。
   * @return {@link CatalogCategory} オブジェクト。
   */
  public static CatalogCategory catalogCategoryEntityTranslate(CatalogCategoryEntity entity) {
    return CatalogCategory.reconstruct(entity.getId(), entity.getName());
  }

  /**
   * エンティティ： {@link CatalogItem} からテーブルエンティティ： {@link CatalogItemEntity} に変換します。
   *
   * @param catalogItem {@link CatalogItem} オブジェクト。
   * @return {@link CatalogItemEntity} オブジェクト。
   */
  public static CatalogItemEntity createCatalogItemEntity(CatalogItem catalogItem) {
    CatalogItemEntity entity = new CatalogItemEntity();
    BeanUtils.copyProperties(catalogItem, entity);
    entity.setIsDeleted(catalogItem.isDeleted());
    return entity;
  }
}
