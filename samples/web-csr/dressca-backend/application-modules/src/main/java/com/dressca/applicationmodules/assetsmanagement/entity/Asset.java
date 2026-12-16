package com.dressca.applicationmodules.assetsmanagement.entity;

import com.dressca.applicationmodules.assetsmanagement.AssetTypes;
import com.dressca.applicationmodules.assetsmanagement.internal.constant.AssetManagementExceptionIdConstants;
import com.dressca.systemcommon.util.ApplicationContextWrapper;
import java.util.Locale;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.ToString;
import org.springframework.context.MessageSource;

/**
 * アセットのエンティティです。
 */
@Getter
@ToString
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class Asset {

  @NonNull
  private UUID id;
  @NonNull
  private String assetCode;
  @NonNull
  private String assetType;

  private Asset(@NonNull UUID id, @NonNull String assetCode, @NonNull String assetType) {
    if (!AssetTypes.isSupportedAssetTypes(assetType)) {
      MessageSource messages =
          (MessageSource) ApplicationContextWrapper.getBean(MessageSource.class);
      String message =
          messages.getMessage(AssetManagementExceptionIdConstants.E_ASSET_TYPE_NOT_SUPPORTED,
              new String[] {assetType}, Locale.getDefault());

      throw new IllegalArgumentException(message);
    }
    this.id = id;
    this.assetCode = assetCode;
    this.assetType = assetType;
  }

  /**
   * 既存のアセットを再構築します。
   *
   * @param id アセット ID 。
   * @param assetCode アセットコード。
   * @param assetType アセットタイプ。
   * @return アセット。
   * @throws IllegalArgumentException サポートされていないアセットタイプが指定された場合。
   */
  public static Asset reconstruct(UUID id, String assetCode, String assetType) {
    return new Asset(id, assetCode, assetType);
  }
}
