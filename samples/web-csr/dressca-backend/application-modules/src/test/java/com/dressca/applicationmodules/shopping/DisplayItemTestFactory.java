package com.dressca.applicationmodules.shopping;

import com.dressca.applicationmodules.shopping.entity.DisplayItem;
import com.dressca.applicationmodules.shopping.entity.DisplayItemAsset;
import com.dressca.applicationmodules.shopping.entity.DisplayItemBrand;
import com.dressca.applicationmodules.shopping.entity.DisplayItemCategory;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.BeanUtils;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * DB からの復元でのみ生成するエンティティを、テストデータとして作成するクラスです。
 * MyBatis と同様に、 private の引数なしコンストラクターで生成し、フィールドに値を設定します。
 */
public final class DisplayItemTestFactory {

  private DisplayItemTestFactory() {}

  /**
   * 陳列品を作成します。
   *
   * @param id 陳列品 ID 。
   * @param name 陳列品の名前。
   * @param price 単価。
   * @param assets 陳列品アセットのリスト。
   * @return 陳列品。
   */
  public static DisplayItem createDisplayItem(UUID id, String name, BigDecimal price,
      List<DisplayItemAsset> assets) {
    return create(DisplayItem.class,
        Map.of("id", id, "name", name, "description", "Description.", "price", price,
            "productCode", "C000000001", "displayItemCategoryId", UUID.randomUUID(),
            "displayItemBrandId", UUID.randomUUID(), "isDeleted", false, "assets", assets));
  }

  /**
   * 陳列品アセットを作成します。
   *
   * @param displayItemId 陳列品 ID 。
   * @param assetCode アセットコード。
   * @return 陳列品アセット。
   */
  public static DisplayItemAsset createAsset(UUID displayItemId, String assetCode) {
    return create(DisplayItemAsset.class,
        Map.of("displayItemId", displayItemId, "assetCode", assetCode));
  }

  /**
   * 陳列品ブランドを作成します。
   *
   * @param name 陳列品ブランド名。
   * @return 陳列品ブランド。
   */
  public static DisplayItemBrand createBrand(String name) {
    return create(DisplayItemBrand.class, Map.of("id", UUID.randomUUID(), "name", name));
  }

  /**
   * 陳列品カテゴリを作成します。
   *
   * @param name 陳列品カテゴリ名。
   * @return 陳列品カテゴリ。
   */
  public static DisplayItemCategory createCategory(String name) {
    return create(DisplayItemCategory.class, Map.of("id", UUID.randomUUID(), "name", name));
  }

  private static <T> T create(Class<T> entityClass, Map<String, Object> fields) {
    T entity = BeanUtils.instantiateClass(entityClass);
    fields.forEach((name, value) -> ReflectionTestUtils.setField(entity, name, value));
    return entity;
  }
}
