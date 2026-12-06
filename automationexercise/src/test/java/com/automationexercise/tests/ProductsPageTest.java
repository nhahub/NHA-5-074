package com.automationexercise.tests;

import com.automationexercise.basetest.BaseTest;
import com.automationexercise.pages.ProductsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

public class ProductsPageTest extends BaseTest {

    private static final String BLUE_TOP = "Blue Top";
    private static final String PARTIAL_TOP = "Top";
    private static final String SEARCH_JEANS = "Jeans";
    private static final String SEARCH_TSHIRT = "Tshirt";
    private static final String SEARCH_DRESS = "Dress";

    @Test(priority = 1, groups = {"epic2", "products"}, description = "EP2_TC039 Access All Products Page from Header")
    public void ep2_tc039_accessAllProductsPageFromHeader() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();

        Assert.assertTrue(
                productsPage.isAllProductsPageVisible(),
                "[EP2_TC039 | epic2 | products] ALL PRODUCTS page was not displayed at URL: " + driver.getCurrentUrl()
        );
        Assert.assertTrue(
                productsPage.getDisplayedProductsCount() > 0,
                "[EP2_TC039 | epic2 | products] Expected products on All Products page at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 2, groups = {"epic2", "products"}, description = "EP2_TC040 Verify Product Card Elements on All Products Page")
    public void ep2_tc040_verifyProductCardElementsOnAllProductsPage() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.hoverFirstProductCard();

        Assert.assertTrue(
                productsPage.areAllProductCardsComplete(),
                "[EP2_TC040 | epic2 | products] One or more product cards are missing image, price in Rs., name, or action links at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 3, groups = {"epic2", "products"}, description = "EP2_TC045 Open Product Details Page from All Products Page")
    public void ep2_tc045_openProductDetailsPageFromAllProductsPage() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.openFirstProductDetails();

        Assert.assertTrue(
                productsPage.isProductDetailsVisible(),
                "[EP2_TC045 | epic2 | products] Product details fields were not visible at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 4, groups = {"epic2", "products"}, description = "EP2_TC046 Verify Product Information")
    public void ep2_tc046_verifyProductInformationOnDetailsPage() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.openProductDetailsByName(BLUE_TOP);

        Assert.assertTrue(
                productsPage.isProductDetailsVisible(),
                "[EP2_TC046 | epic2 | products] Expected category, price, availability, condition and brand on product details at URL: " + driver.getCurrentUrl()
        );
        Assert.assertEquals(
                productsPage.getProductDetailName(),
                BLUE_TOP,
                "[EP2_TC046 | epic2 | products] Expected product name '" + BLUE_TOP + "' at URL: " + driver.getCurrentUrl()
        );
        Assert.assertTrue(
                productsPage.getProductDetailPrice().contains("Rs. 500"),
                "[EP2_TC046 | epic2 | products] Expected price 'Rs. 500' on product details at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 5, groups = {"epic2", "products"}, description = "EP2_TC047 Verify Product Image on Details Page")
    public void ep2_tc047_verifyProductImageOnDetailsPage() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.openProductDetailsByName(BLUE_TOP);

        Assert.assertTrue(
                productsPage.isProductDetailImageLoaded(),
                "[EP2_TC047 | epic2 | products] Product detail image did not load properly at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 6, groups = {"epic2", "products"}, description = "EP2_TC050 Search Product by Full Name")
    public void ep2_tc050_searchProductByFullName() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.searchProduct(BLUE_TOP);

        Assert.assertTrue(
                productsPage.isSearchedProductsHeadingVisible(),
                "[EP2_TC050 | epic2 | products] SEARCHED PRODUCTS heading was not displayed at URL: " + driver.getCurrentUrl()
        );
        Assert.assertTrue(
                productsPage.getDisplayedProductNames().contains(BLUE_TOP),
                "[EP2_TC050 | epic2 | products] Expected '" + BLUE_TOP + "' in search results at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 7, groups = {"epic2", "products"}, description = "EP2_TC051 Search Product by Partial Keyword")
    public void ep2_tc051_searchProductByPartialKeyword() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.searchProduct(PARTIAL_TOP);

        List<String> names = productsPage.getDisplayedProductNames();
        Assert.assertTrue(
                productsPage.isSearchedProductsHeadingVisible(),
                "[EP2_TC051 | epic2 | products] SEARCHED PRODUCTS heading was not displayed at URL: " + driver.getCurrentUrl()
        );
        Assert.assertTrue(
                names.size() >= 2,
                "[EP2_TC051 | epic2 | products] Expected multiple products matching '" + PARTIAL_TOP + "' at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 8, groups = {"epic2", "products"}, description = "EP2_TC052 Open Product Details from Search Results")
    public void ep2_tc052_openProductDetailsFromSearchResults() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.searchProduct(BLUE_TOP);
        productsPage.openProductDetailsByName(BLUE_TOP);

        Assert.assertEquals(
                productsPage.getProductDetailName(),
                BLUE_TOP,
                "[EP2_TC052 | epic2 | products] Expected '" + BLUE_TOP + "' details page at URL: " + driver.getCurrentUrl()
        );
        Assert.assertTrue(
                productsPage.isProductDetailsVisible(),
                "[EP2_TC052 | epic2 | products] Product details were not displayed from search result at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 9, groups = {"epic2", "products"}, description = "EP2_TC053 Perform Consecutive Searches with Different Keywords")
    public void ep2_tc053_performConsecutiveSearchesWithDifferentKeywords() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.searchProduct(BLUE_TOP);
        productsPage.searchProduct(SEARCH_JEANS);

        List<String> secondResults = productsPage.getDisplayedProductNames();
        Assert.assertFalse(
                secondResults.isEmpty(),
                "[EP2_TC053 | epic2 | products] Expected results for '" + SEARCH_JEANS + "' at URL: " + driver.getCurrentUrl()
        );
        Assert.assertFalse(
                secondResults.contains(BLUE_TOP),
                "[EP2_TC053 | epic2 | products] Previous keyword product '" + BLUE_TOP + "' still appeared at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 10, groups = {"epic2", "products"}, description = "EP2_TC057 Verify Results Match Keyword 'Tshirt'")
    public void ep2_tc057_verifyResultsMatchKeywordTshirt() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.searchProduct(SEARCH_TSHIRT);

        List<String> names = productsPage.getDisplayedProductNames();
        Assert.assertTrue(
                productsPage.isSearchedProductsHeadingVisible(),
                "[EP2_TC057 | epic2 | products] SEARCHED PRODUCTS heading was not displayed at URL: " + driver.getCurrentUrl()
        );
        Assert.assertFalse(
                names.isEmpty(),
                "[EP2_TC057 | epic2 | products] Expected Tshirt search results at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 11, groups = {"epic2", "products"}, description = "EP2_TC067 Verify Category Sidebar Lists Women, Men and Kids")
    public void ep2_tc067_verifyCategorySidebarListsWomenMenAndKids() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();

        List<String> categories = productsPage.getMainCategoryNames();
        Assert.assertTrue(
                categories.contains("WOMEN") && categories.contains("MEN") && categories.contains("KIDS"),
                "[EP2_TC067 | epic2 | products] Expected WOMEN, MEN, and KIDS in Category sidebar (" + categories + ") at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 12, groups = {"epic2", "products"}, description = "EP2_TC068 Expand Women Category")
    public void ep2_tc068_expandWomenCategory() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.expandMainCategory("Women");

        Assert.assertTrue(
                productsPage.isSubCategoryVisibleByName("Women", "Dress")
                        && productsPage.isSubCategoryVisibleByName("Women", "Tops")
                        && productsPage.isSubCategoryVisibleByName("Women", "Saree"),
                "[EP2_TC068 | epic2 | products] Women sub-categories (Dress, Tops, Saree) were not visible after expanding at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 13, groups = {"epic2", "products"}, description = "EP2_TC071 Expand Categories from the All Products Page")
    public void ep2_tc071_expandCategoriesFromAllProductsPage() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();

        productsPage.expandMainCategory("Women");
        Assert.assertTrue(
                productsPage.isSubCategoryVisibleByName("Women", "Dress")
                        && productsPage.isSubCategoryVisibleByName("Women", "Tops")
                        && productsPage.isSubCategoryVisibleByName("Women", "Saree"),
                "[EP2_TC071 | epic2 | products] Women sub-categories were not visible at URL: " + driver.getCurrentUrl()
        );

        productsPage.expandMainCategory("Men");
        Assert.assertTrue(
                productsPage.isSubCategoryVisibleByName("Men", "Tshirts")
                        && productsPage.isSubCategoryVisibleByName("Men", "Jeans"),
                "[EP2_TC071 | epic2 | products] Men sub-categories were not visible at URL: " + driver.getCurrentUrl()
        );

        productsPage.expandMainCategory("Kids");
        Assert.assertTrue(
                productsPage.isSubCategoryVisibleByName("Kids", "Dress")
                        && productsPage.isSubCategoryVisibleByName("Kids", "Tops & Shirts"),
                "[EP2_TC071 | epic2 | products] Kids sub-categories were not visible at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 14, groups = {"epic2", "products"}, description = "EP2_TC075 Filter Products by Women > Tops")
    public void ep2_tc075_filterProductsByWomenTops() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.selectCategoryAndWaitForHeading("Women", "/category_products/2", "WOMEN - TOPS PRODUCTS");

        Assert.assertTrue(
                productsPage.getSectionHeadingText().toUpperCase().contains("WOMEN - TOPS PRODUCTS"),
                "[EP2_TC075 | epic2 | products] Expected WOMEN - TOPS PRODUCTS heading at URL: " + driver.getCurrentUrl()
        );
        Assert.assertFalse(
                productsPage.getDisplayedProductNames().isEmpty(),
                "[EP2_TC075 | epic2 | products] Expected products under Women > Tops at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 15, groups = {"epic2", "products"}, description = "EP2_TC076 Filter Products by Men > Jeans")
    public void ep2_tc076_filterProductsByMenJeans() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.selectCategoryAndWaitForHeading("Men", "/category_products/6", "MEN - JEANS PRODUCTS");

        Assert.assertTrue(
                productsPage.getSectionHeadingText().toUpperCase().contains("MEN - JEANS PRODUCTS"),
                "[EP2_TC076 | epic2 | products] Expected MEN - JEANS PRODUCTS heading at URL: " + driver.getCurrentUrl()
        );
        Assert.assertFalse(
                productsPage.getDisplayedProductNames().isEmpty(),
                "[EP2_TC076 | epic2 | products] Expected products under Men > Jeans at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 16, groups = {"epic2", "products"}, description = "EP2_TC082 Verify Breadcrumb on Sub-Category Page")
    public void ep2_tc082_verifyBreadcrumbOnSubCategoryPage() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.selectCategoryAndWaitForHeading("Women", "/category_products/2", "WOMEN - TOPS PRODUCTS");

        Assert.assertFalse(
                productsPage.getBreadcrumbText().isEmpty(),
                "[EP2_TC082 | epic2 | products] Breadcrumb text was empty on sub-category page at URL: " + driver.getCurrentUrl()
        );
        productsPage.clickBreadcrumbProductsLink();
        Assert.assertTrue(
                productsPage.isAllProductsPageVisible(),
                "[EP2_TC082 | epic2 | products] Clicking Products in breadcrumb did not return to All Products at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 17, groups = {"epic2", "products"}, description = "EP2_TC086 Verify Brand Names in Brands Sidebar")
    public void ep2_tc086_verifyBrandNamesInBrandsSidebar() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();

        List<String> brands = productsPage.getBrandTexts();
        String joinedUpper = String.join(" | ", brands).toUpperCase();
        String[] expectedBrands = {"POLO", "H&M", "MADAME", "MAST & HARBOUR", "BABYHUG", "ALLEN SOLLY JUNIOR", "KOOKIE KIDS", "BIBA"};
        for (String expected : expectedBrands) {
            Assert.assertTrue(
                    joinedUpper.contains(expected),
                    "[EP2_TC086 | epic2 | products] Missing expected brand '" + expected + "' in sidebar (" + brands + ") at URL: " + driver.getCurrentUrl()
            );
        }
    }

    @Test(priority = 18, groups = {"epic2", "products"}, description = "EP2_TC090 Filter Products by Brand Polo")
    public void ep2_tc090_filterProductsByBrandPolo() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.selectBrandAndWaitForHeading("Polo", "BRAND - POLO PRODUCTS");

        Assert.assertTrue(
                productsPage.getSectionHeadingText().toUpperCase().contains("BRAND - POLO PRODUCTS"),
                "[EP2_TC090 | epic2 | products] Expected BRAND - POLO PRODUCTS heading at URL: " + driver.getCurrentUrl()
        );
        Assert.assertFalse(
                productsPage.getDisplayedProductNames().isEmpty(),
                "[EP2_TC090 | epic2 | products] Expected products under Brand Polo at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 19, groups = {"epic2", "products"}, description = "EP2_TC091 Switch from Polo to H&M Brand")
    public void ep2_tc091_switchFromPoloToHmBrand() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.selectBrandAndWaitForHeading("Polo", "BRAND - POLO PRODUCTS");
        productsPage.selectBrandAndWaitForHeading("H&M", "BRAND - H&M PRODUCTS");

        Assert.assertTrue(
                productsPage.getSectionHeadingText().toUpperCase().contains("BRAND - H&M PRODUCTS"),
                "[EP2_TC091 | epic2 | products] Expected BRAND - H&M PRODUCTS heading after switching brand at URL: " + driver.getCurrentUrl()
        );
        Assert.assertFalse(
                productsPage.getDisplayedProductNames().isEmpty(),
                "[EP2_TC091 | epic2 | products] Expected H&M products at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 20, groups = {"epic2", "products"}, description = "EP2_TC096 Verify Brand on Product Details Matches Selected Brand")
    public void ep2_tc096_verifyBrandOnProductDetailsMatchesSelectedBrand() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.selectBrandAndWaitForHeading("Polo", "BRAND - POLO PRODUCTS");
        productsPage.openFirstProductDetails();

        Assert.assertTrue(
                productsPage.getProductDetailBrand().toUpperCase().contains("POLO"),
                "[EP2_TC096 | epic2 | products] Product details brand did not match Polo at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 22, groups = {"epic2", "products"}, description = "EP2_TC108 Add a Product to Cart from All Products Page")
    public void ep2_tc108_addProductToCartFromAllProductsPage() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.addFirstProductToCartFromList();

        Assert.assertTrue(
                productsPage.isCartModalVisible(),
                "[EP2_TC108 | epic2 | products] Cart confirmation modal was not visible at URL: " + driver.getCurrentUrl()
        );
        Assert.assertTrue(
                productsPage.getCartModalMessage().contains("Your product has been added to cart."),
                "[EP2_TC108 | epic2 | products] Unexpected cart modal message at URL: " + driver.getCurrentUrl()
        );
        productsPage.clickContinueShopping();
    }

    @Test(priority = 23, groups = {"epic2", "products"}, description = "EP2_TC110 Continue Shopping After Adding a Product")
    public void ep2_tc110_continueShoppingAfterAddingProductFromList() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.addFirstProductToCartFromList();
        productsPage.clickContinueShopping();

        Assert.assertTrue(
                productsPage.isAllProductsPageVisible(),
                "[EP2_TC110 | epic2 | products] Expected to stay on All Products page after Continue Shopping at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 24, groups = {"epic2", "products"}, description = "EP2_TC123 Add a Product to Cart from Product Details Page")
    public void ep2_tc123_addProductToCartFromProductDetailsPage() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductDetailsById(1);
        productsPage.clickAddToCartOnDetailsPage();

        Assert.assertTrue(
                productsPage.isCartModalVisible(),
                "[EP2_TC123 | epic2 | products] Cart modal did not open from product details at URL: " + driver.getCurrentUrl()
        );
        Assert.assertTrue(
                productsPage.getCartModalMessage().contains("Your product has been added to cart."),
                "[EP2_TC123 | epic2 | products] Unexpected cart modal message at URL: " + driver.getCurrentUrl()
        );
        productsPage.clickContinueShopping();
    }

    @Test(priority = 25, groups = {"epic2", "products"}, description = "EP2_TC125 Continue Shopping After Adding from Details Page")
    public void ep2_tc125_continueShoppingAfterAddingFromDetailsPage() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductDetailsById(1);
        productsPage.clickAddToCartOnDetailsPage();
        productsPage.clickContinueShopping();

        Assert.assertEquals(
                productsPage.getProductDetailName(),
                BLUE_TOP,
                "[EP2_TC125 | epic2 | products] Expected to stay on product details page after Continue Shopping at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 26, groups = {"epic2", "products"}, description = "EP2_TC127 Verify Default Quantity on Details Page")
    public void ep2_tc127_verifyDefaultQuantityOnDetailsPage() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductDetailsById(1);

        Assert.assertEquals(
                productsPage.getDefaultProductQuantity(),
                "1",
                "[EP2_TC127 | epic2 | products] Default quantity on product details page was not 1 at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 27, groups = {"epic2", "products"}, description = "EP2_TC137 Submit a Review with Valid Data")
    public void ep2_tc137_submitProductReviewWithValidData() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductDetailsById(1);
        productsPage.submitProductReview("Reviewer", "reviewer@example.com", "Great item.");

        Assert.assertEquals(
                productsPage.getReviewSuccessMessage(),
                "Thank you for your review.",
                "[EP2_TC137 | epic2 | products] Review confirmation message did not match expected at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 28, groups = {"epic2", "products"}, description = "EP2_TC055 Search with Leading and Trailing Spaces")
    public void ep2_tc055_searchWithLeadingAndTrailingSpaces() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.searchProduct("  " + BLUE_TOP + "  ");

        Assert.assertTrue(
                productsPage.isSearchedProductsHeadingVisible(),
                "[EP2_TC055 | epic2 | products] SEARCHED PRODUCTS heading was not displayed at URL: " + driver.getCurrentUrl()
        );
        Assert.assertTrue(
                productsPage.getDisplayedProductNames().contains(BLUE_TOP),
                "[EP2_TC055 | epic2 | products] Expected '" + BLUE_TOP + "' when searching with leading/trailing spaces at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 29, groups = {"epic2", "products"}, description = "EP2_TC058 Verify Results Match Keyword 'Dress'")
    public void ep2_tc058_verifyResultsMatchKeywordDress() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.searchProduct(SEARCH_DRESS);

        List<String> names = productsPage.getDisplayedProductNames();
        Assert.assertTrue(
                productsPage.isSearchedProductsHeadingVisible(),
                "[EP2_TC058 | epic2 | products] SEARCHED PRODUCTS heading was not displayed at URL: " + driver.getCurrentUrl()
        );
        Assert.assertFalse(
                names.isEmpty(),
                "[EP2_TC058 | epic2 | products] Expected Dress search results at URL: " + driver.getCurrentUrl()
        );
        boolean allMatchDress = names.stream().allMatch(n -> n.toLowerCase().contains("dress"));
        Assert.assertTrue(
                allMatchDress,
                "[EP2_TC058 | epic2 | products] Found product not matching 'Dress' (" + names + ") at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 30, groups = {"epic2", "products"}, description = "EP2_TC060 Search with an Empty Search Box")
    public void ep2_tc060_searchWithEmptySearchBox() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.enterSearchKeyword("");
        productsPage.clickSearchButtonWithoutHeadingWait();

        Assert.assertTrue(
                productsPage.isValidationPromptDisplayed(),
                "[EP2_TC060 | epic2 | products] Expected prompt message asking user to enter a product name for empty search at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 31, groups = {"epic2", "products"}, description = "EP2_TC061 Search with Spaces Only")
    public void ep2_tc061_searchWithSpacesOnly() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.enterSearchKeyword("   ");
        productsPage.clickSearchButtonWithoutHeadingWait();

        Assert.assertTrue(
                productsPage.isValidationPromptDisplayed(),
                "[EP2_TC061 | epic2 | products] Expected 'Enter a valid input' prompt message for spaces-only search at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 32, groups = {"epic2", "products"}, description = "EP2_TC080 Filter Products by Kids > Dress")
    public void ep2_tc080_filterProductsByKidsDress() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.selectCategoryAndWaitForHeading("Kids", "/category_products/4", "KIDS - DRESS PRODUCTS");

        List<String> names = productsPage.getDisplayedProductNames();
        Assert.assertFalse(
                names.isEmpty(),
                "[EP2_TC080 | epic2 | products] Expected products under Kids > Dress at URL: " + driver.getCurrentUrl()
        );
        boolean allDress = names.stream().allMatch(n -> n.toLowerCase().contains("dress"));
        Assert.assertTrue(
                allDress,
                "[EP2_TC080 | epic2 | products] Found non-dress product under KIDS - DRESS PRODUCTS (" + names + ") at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 33, groups = {"epic2", "products"}, description = "EP2_TC056 Search product using Enter Key")
    public void ep2_tc056_searchProductUsingEnterKey() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductsPage();
        productsPage.searchProductUsingEnterKey(BLUE_TOP);

        Assert.assertTrue(
                productsPage.isSearchedProductsHeadingVisible(),
                "[EP2_TC056 | epic2 | products] Pressing Enter did not display SEARCHED PRODUCTS at URL: " + driver.getCurrentUrl()
        );
        Assert.assertTrue(
                productsPage.getDisplayedProductNames().contains(BLUE_TOP),
                "[EP2_TC056 | epic2 | products] Expected '" + BLUE_TOP + "' after pressing Enter at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 34, groups = {"epic2", "products"}, description = "EP2_TC128 Add a Product with Quantity Zero")
    public void ep2_tc128_addProductWithQuantityZero() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductDetailsById(1);
        productsPage.setProductQuantity("0");
        productsPage.clickAddToCartOnDetailsPageWithoutModalWait();

        Assert.assertFalse(
                productsPage.isCartModalVisible(),
                "[EP2_TC128 | epic2 | products] Product should not be added to cart with quantity 0 at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 35, groups = {"epic2", "products"}, description = "EP2_TC129 Add a Product with a Negative Quantity")
    public void ep2_tc129_addProductWithNegativeQuantity() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductDetailsById(1);
        productsPage.setProductQuantity("-1");
        productsPage.clickAddToCartOnDetailsPageWithoutModalWait();

        Assert.assertFalse(
                productsPage.isCartModalVisible(),
                "[EP2_TC129 | epic2 | products] Product should not be added to cart with negative quantity at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 36, groups = {"epic2", "products"}, description = "EP2_TC130 Add a Product with an Empty Quantity")
    public void ep2_tc130_addProductWithEmptyQuantity() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductDetailsById(1);
        productsPage.setProductQuantity("");
        productsPage.clickAddToCartOnDetailsPageWithoutModalWait();

        Assert.assertTrue(
                productsPage.isValidationPromptDisplayed(),
                "[EP2_TC130 | epic2 | products] Expected prompt message asking user to enter a valid quantity (at least 1) at URL: " + driver.getCurrentUrl()
        );
    }

    @Test(priority = 37, groups = {"epic2", "products"}, description = "EP2_TC145 Submit Review with Script Tags in the Name Field")
    public void ep2_tc145_submitReviewWithScriptTagsInNameField() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.openProductDetailsById(1);
        productsPage.submitProductReview("<script>alert('XSS')</script>", "reviewer@example.com", "Great item.");

        Assert.assertNotEquals(
                productsPage.getReviewSuccessMessage(),
                "Thank you for your review.",
                "[EP2_TC145 | epic2 | products] Review with script tag in name should not show success confirmation at URL: " + driver.getCurrentUrl()
        );
    }
}
