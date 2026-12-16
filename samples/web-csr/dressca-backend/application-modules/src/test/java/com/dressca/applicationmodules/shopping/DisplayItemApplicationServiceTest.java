package com.dressca.applicationmodules.shopping;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.dressca.applicationmodules.ApplicationModulesTestConfig;
import com.dressca.applicationmodules.shopping.entity.DisplayItem;
import com.dressca.applicationmodules.shopping.entity.DisplayItemBrand;
import com.dressca.applicationmodules.shopping.entity.DisplayItemCategory;
import com.dressca.applicationmodules.shopping.internal.domain.repository.DisplayItemBrandRepository;
import com.dressca.applicationmodules.shopping.internal.domain.repository.DisplayItemCategoryRepository;
import com.dressca.applicationmodules.shopping.internal.domain.repository.DisplayItemRepository;
import com.dressca.systemcommon.log.AbstractStructuredLogger;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.context.MessageSourceAutoConfiguration;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * {@link DisplayItemApplicationService}の動作をテストするクラスです。
 */
@Import(ApplicationModulesTestConfig.class)
@ExtendWith({SpringExtension.class, MockitoExtension.class})
@TestPropertySource(properties = "spring.messages.basename=applicationmodules.messages")
@ImportAutoConfiguration(MessageSourceAutoConfiguration.class)
public class DisplayItemApplicationServiceTest {
  @Mock
  private DisplayItemRepository displayItemRepository;
  @Mock
  private DisplayItemBrandRepository displayItemBrandRepository;
  @Mock
  private DisplayItemCategoryRepository displayItemCategoryRepository;
  @Mock
  private AbstractStructuredLogger apLog;

  @Autowired
  private MessageSource messages;

  private DisplayItemApplicationService service;

  @BeforeEach
  void setUp() {
    service = new DisplayItemApplicationService(messages, displayItemRepository,
        displayItemBrandRepository, displayItemCategoryRepository, apLog);
  }

  @Test
  void testGetDisplayItems_正常系_リポジトリのfindByBrandIdAndCategoryIdを1回呼出す() {
    // Arrange
    UUID brandId = UUID.randomUUID();
    UUID categoryId = UUID.randomUUID();
    int page = 1;
    int pageSize = 20;

    // Act
    service.getDisplayItems(brandId, categoryId, page, pageSize);

    // Assert
    verify(this.displayItemRepository, times(1)).findByBrandIdAndCategoryId(brandId, categoryId,
        page, pageSize);
  }

  @Test
  void testGetDisplayItems_正常系_指定した条件の陳列品のリストが返却される() {
    // Arrange
    UUID brandId = UUID.randomUUID();
    UUID categoryId = UUID.randomUUID();
    int page = 1;
    int pageSize = 20;
    UUID targetId = UUID.randomUUID();
    DisplayItem displayItem = createDisplayItem(targetId);
    List<DisplayItem> expectedDisplayItemList = new ArrayList<>(Arrays.asList(displayItem));
    when(this.displayItemRepository.findByBrandIdAndCategoryId(brandId, categoryId, page, pageSize))
        .thenReturn(expectedDisplayItemList);

    // Act
    List<DisplayItem> actualDisplayItemList =
        service.getDisplayItems(brandId, categoryId, page, pageSize);

    // Assert
    assertThat(actualDisplayItemList).isEqualTo(expectedDisplayItemList);
  }

  @Test
  void testCountDisplayItems_正常系_リポジトリのcountByBrandIdAndCategoryIdを1回呼出す() {
    // Arrange
    UUID brandId = UUID.randomUUID();
    UUID categoryId = UUID.randomUUID();
    when(this.displayItemRepository.countByBrandIdAndCategoryId(any(), any())).thenReturn(1);

    // Act
    service.countDisplayItems(brandId, categoryId);

    // Assert
    verify(this.displayItemRepository, times(1)).countByBrandIdAndCategoryId(any(), any());
  }

  @Test
  void testGetBrands_正常系_リポジトリのgetAllを1回呼出す() {
    // Arrange
    List<DisplayItemBrand> brands = List.of(createBrand("dummy"));
    when(this.displayItemBrandRepository.getAll()).thenReturn(brands);

    // Act
    service.getBrands();

    // Assert
    verify(this.displayItemBrandRepository, times(1)).getAll();
  }

  @Test
  void testGetCategories_正常系_リポジトリのgetAllを1回呼出す() {
    // Arrange
    List<DisplayItemCategory> categories = List.of(createCategory("dummy"));
    when(this.displayItemCategoryRepository.getAll()).thenReturn(categories);

    // Act
    service.getCategories();

    // Assert
    verify(this.displayItemCategoryRepository, times(1)).getAll();
  }

  private DisplayItem createDisplayItem(UUID id) {
    // 陳列品は DB からの復元でのみ生成するため、 MyBatis と同様にフィールドへ値を設定する
    DisplayItem displayItem = BeanUtils.instantiateClass(DisplayItem.class);
    ReflectionTestUtils.setField(displayItem, "id", id);
    ReflectionTestUtils.setField(displayItem, "name", "Name");
    ReflectionTestUtils.setField(displayItem, "description", "Description.");
    ReflectionTestUtils.setField(displayItem, "price", BigDecimal.valueOf(100_000_000L));
    ReflectionTestUtils.setField(displayItem, "productCode", "C000000001");
    ReflectionTestUtils.setField(displayItem, "displayItemCategoryId", UUID.randomUUID());
    ReflectionTestUtils.setField(displayItem, "displayItemBrandId", UUID.randomUUID());
    return displayItem;
  }

  private DisplayItemBrand createBrand(String name) {
    DisplayItemBrand brand = BeanUtils.instantiateClass(DisplayItemBrand.class);
    ReflectionTestUtils.setField(brand, "id", UUID.randomUUID());
    ReflectionTestUtils.setField(brand, "name", name);
    return brand;
  }

  private DisplayItemCategory createCategory(String name) {
    DisplayItemCategory category = BeanUtils.instantiateClass(DisplayItemCategory.class);
    ReflectionTestUtils.setField(category, "id", UUID.randomUUID());
    ReflectionTestUtils.setField(category, "name", name);
    return category;
  }
}
