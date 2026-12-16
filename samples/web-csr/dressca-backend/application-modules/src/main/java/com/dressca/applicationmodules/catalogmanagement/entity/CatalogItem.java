package com.dressca.applicationmodules.catalogmanagement.entity;

import com.dressca.systemcommon.util.UuidGenerator;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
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
 * カタログアイテムのエンティティです。
 */
@Getter
@ToString
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class CatalogItem {
  @NonNull
  private UUID id;
  private List<CatalogItemAsset> assets = new ArrayList<>();
  private CatalogCategory catalogCategory;
  private CatalogBrand catalogBrand;
  @NonNull
  private String name;
  @NonNull
  private String description;
  @NonNull
  private BigDecimal price;
  @NonNull
  private String productCode;
  @NonNull
  private UUID catalogCategoryId;
  @NonNull
  private UUID catalogBrandId;
  private boolean isDeleted;
  @NonNull
  private OffsetDateTime rowVersion;

  private CatalogItem(@NonNull UUID id, @NonNull String name, @NonNull String description,
      @NonNull BigDecimal price, @NonNull String productCode, @NonNull UUID catalogCategoryId,
      @NonNull UUID catalogBrandId, boolean isDeleted, @NonNull OffsetDateTime rowVersion) {
    this.id = id;
    this.name = name;
    this.description = description;
    this.price = price;
    this.productCode = productCode;
    this.catalogCategoryId = catalogCategoryId;
    this.catalogBrandId = catalogBrandId;
    this.isDeleted = isDeleted;
    this.rowVersion = rowVersion;
  }

  /**
   * 登録用のカタログアイテムを作成します。 ID と行バージョンは自動で設定します。
   *
   * @param name 商品名。
   * @param description 商品説明。
   * @param price 単価。
   * @param productCode プロダクトコード。
   * @param catalogCategoryId カタログカテゴリ ID 。
   * @param catalogBrandId カタログブランド ID 。
   * @param isDeleted 削除済みかどうか。 true なら削除済み、 false なら未削除。
   * @return 登録用のカタログアイテム。
   */
  public static CatalogItem createCatalogItemForRegistration(String name, String description,
      BigDecimal price, String productCode, UUID catalogCategoryId, UUID catalogBrandId,
      boolean isDeleted) {
    return new CatalogItem(UuidGenerator.generate(), name, description, price, productCode,
        catalogCategoryId, catalogBrandId, isDeleted, OffsetDateTime.now());
  }

  /**
   * 更新用のカタログアイテムを作成します。
   *
   * @param id 更新対象のカタログアイテム ID 。
   * @param name 商品名。
   * @param description 商品説明。
   * @param price 単価。
   * @param productCode プロダクトコード。
   * @param catalogCategoryId カタログカテゴリ ID 。
   * @param catalogBrandId カタログブランド ID 。
   * @param isDeleted 削除済みかどうか。 true なら削除済み、 false なら未削除。
   * @param rowVersion 変更前の行バージョン。楽観ロックの判定に使用します。
   * @return 更新用のカタログアイテム。
   */
  public static CatalogItem createCatalogItemForUpdate(UUID id, String name, String description,
      BigDecimal price, String productCode, UUID catalogCategoryId, UUID catalogBrandId,
      boolean isDeleted, OffsetDateTime rowVersion) {
    return new CatalogItem(id, name, description, price, productCode, catalogCategoryId,
        catalogBrandId, isDeleted, rowVersion);
  }

  /**
   * 商品名を変更します。
   *
   * @param name 変更後の商品名。
   */
  public void changeName(@NonNull String name) {
    this.name = name;
  }
}
