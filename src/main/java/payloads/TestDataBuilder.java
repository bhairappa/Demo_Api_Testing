// src/main/java/payloads/TestDataBuilder.java
package payloads;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import pojos.ecommerce.OrderDetail;
import pojos.ecommerce.OrderRequest;
import pojos.place.AddPlaceRequest;
import pojos.place.Location;
import utilities.TokenManager;

public class TestDataBuilder {

    public static AddPlaceRequest buildAddPlacePayload(String name, String language, String address) {
        Location loc = new Location();
        loc.setLat(-38.383494);
        loc.setLng(33.427362);

        AddPlaceRequest placeRequest = new AddPlaceRequest();
        placeRequest.setLocation(loc);
        placeRequest.setAccuracy(50);
        placeRequest.setName(name);
        placeRequest.setPhone_number("(+91) 983 893 3937");
        placeRequest.setAddress(address);
        placeRequest.setTypes(Arrays.asList("shoe park", "shop"));
        placeRequest.setWebsite("http://google.com");
        placeRequest.setLanguage(language);

        return placeRequest;
    }
    public static OrderRequest buildOrderPayload(String country, String productId) {
        OrderDetail orderDetail = new OrderDetail();
        orderDetail.setCountry(country);
        orderDetail.setProductOrderedId(productId);

        OrderRequest orderRequest = new OrderRequest();
        orderRequest.setOrders(Collections.singletonList(orderDetail));
        return orderRequest;
    }
    
    public static Map<String, Object> buildCreateProductParams(String productName, String price) {
        Map<String, Object> formParams = new HashMap<>();
        formParams.put("productName", productName);
        formParams.put("productAddedBy", TokenManager.getUserId());
        formParams.put("productCategory", "electronics");
        formParams.put("productSubCategory", "computers");
        formParams.put("productPrice", price);
        formParams.put("productDescription", "Dell XPS");
        formParams.put("productFor", "men");
        return formParams;
    }
    
}