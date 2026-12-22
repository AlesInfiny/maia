package com.dressca.applicationmodules.assetsmanagement.internal.infrastructure.repository.mybatis.translator;

import com.dressca.applicationmodules.assetsmanagement.entity.Asset;
import com.dressca.applicationmodules.assetsmanagement.internal.infrastructure.repository.mybatis.generated.entity.AssetEntity;

/**
 * アセット管理コンテキストにおいて、テーブルエンティティとエンティティを相互に変換するクラスです。
 */
public class AssetEntityTranslator {

  /**
   * テーブルエンティティ： {@link AssetEntity} をエンティティ： {@link Asset} に変換します。
   *
   * @param entity {@link AssetEntity} オブジェクト。
   * @return {@link Asset} オブジェクト。
   */
  public static Asset assetEntityTranslate(AssetEntity entity) {
    return Asset.reconstruct(entity.getId(), entity.getAssetCode(), entity.getAssetType());
  }
}
