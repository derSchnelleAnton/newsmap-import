package at.mci.newsmap.importer.transformer.steps;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import at.mci.newsmap.importer.ArticleWrapper;
import at.mci.newsmap.importer.data.entity.Article;
import at.mci.newsmap.importer.data.entity.location.City;
import at.mci.newsmap.importer.data.entity.location.Country;
import at.mci.newsmap.importer.data.entity.location.Location;
import at.mci.newsmap.importer.data.entity.location.Region;
import at.mci.newsmap.importer.service.GeocoderService;
import at.mci.newsmap.importer.service.HttpService;
import at.mci.newsmap.importer.service.LLM.GeocodingAgentInput;
import at.mci.newsmap.importer.service.LLM.Request;
import at.mci.newsmap.importer.transformer.Transforms;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;

@Slf4j
@NoArgsConstructor
@Component
public class SlimGeocoderStep implements Transforms<ArticleWrapper> {
    private HttpService httpService;
    private String baseUrl;
    private String apiKey;
    private String agentId;
    private Integer agentVersion;
    private ObjectMapper objectMapper;
    private GeocoderService geocoderService;

    @Autowired
    public SlimGeocoderStep(
        HttpService httpService,
        @Qualifier("mistralBaseUrl") String baseUrl,
        @Qualifier("mistralApiKey") String apiKey,
        @Qualifier("geocoderAgentId") String agentId,
        @Qualifier("geocoderAgentVersion") Integer agentVersion,
        ObjectMapper objectMapper,
        GeocoderService geocoderService
    ) {
        this.httpService = httpService;
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
        this.agentId = agentId;
        this.agentVersion = agentVersion;
        this.objectMapper = objectMapper;
        this.geocoderService = geocoderService;
    }

    private String getLocationName(Location location) {
        return
            (location.getRawName() != null && !location.getRawName().isBlank())
            ? location.getRawName()
            : (location.getName() != null && !location.getName().isBlank())
                ? location.getName()
                : null;
    }

    @Override
    public CompletableFuture<ArticleWrapper> transform(ArticleWrapper item) {
        Article article = item.getArticle();
        List<Location> rawLocations = new ArrayList<>(article.getLocations());
        List<Location> geocodedLocations = new ArrayList<>();
        
        for (Location rawLocation : rawLocations) {
            if (rawLocation == null) {
                log.warn(
                    "[{}] >> WARN >> raw location is NULL. Continue to next location.",
                    item.getId().toString()
                );
                continue;
            }

            String name = getLocationName(rawLocation);
            if (name == null) {
                log.warn(
                    "[{}] >> WARN >> raw location has no name. Continue to next location.",
                    item.getId().toString()
                );
                continue;
            }

            String featureCollection = geocoderService.get(name);
            String mapBoxLocationType =
                getMapboxLocationType(rawLocation.getClass().getSimpleName());
            GeocodingAgentInput agentInput =
                new GeocodingAgentInput(name, mapBoxLocationType, featureCollection);

            String requestJsonString = null;
            try {
                String agentInputString = objectMapper.writeValueAsString(agentInput);
                Request agentRequest = new Request(agentId, agentVersion, agentInputString);
                requestJsonString = objectMapper.writeValueAsString(agentRequest);
            } catch (JsonProcessingException e) {
                // ERROR
            }
            
            RequestBody body = RequestBody.create(
                requestJsonString,
                MediaType.get("application/json; charset=utf-8")
            );
            okhttp3.Request request = new okhttp3.Request.Builder()
                .url(baseUrl)
                .post(body)
                .addHeader("Content-Type", "application/json")
                .addHeader("Authorization", "Bearer " + apiKey)
                .build();
            String responseString = null;
            try (Response response = httpService.execute(request)) {
                if (!response.isSuccessful()) {
                    log.error(
                        "[{}] >> FAILED >> request to geocoding service failed. Continue to next location. Description: {}",
                        item.getId().toString(),
                        response.code()
                    );
                    continue;
                }

                try (ResponseBody responseBody = response.body()) {
                    if (responseBody == null) {
                        log.error(
                            "[{}] >> FAILED >> response body was empty. Continue to next location.",
                            item.getId().toString()
                        );
                        continue;
                    }
                    responseString = responseBody.string();
                }
                
            } catch (IOException e) {
                throw new RuntimeException("Ran into error while executing request. Message: " + e.getMessage());
            }

            String contentString = new JSONObject(responseString)
                .getJSONArray("outputs")
                .getJSONObject(0)
                .getString("content");

            JsonNode content = null;
            try {
                content = objectMapper.readValue(contentString, JsonNode.class);
            } catch (JsonProcessingException e) {
                // Can be left unhandled here
            }

            String locationName =
                content.has("locationName")
                && !content.get("locationName").isNull()
                    ? content.get("locationName").asText()
                    : null;
            
            String locationType =
                content.has("locationType")
                && !content.get("locationType").isNull()
                    ? content.get("locationType").asText()
                    : null;

            Double latitude =
                content.has("latitude")
                && !content.get("latitude").isNull()
                    ? content.get("latitude").asDouble()
                    : null;

            Double longitude = 
                content.has("longitude")
                && !content.get("longitude").isNull()
                    ? content.get("longitude").asDouble()
                    : null;
        
            Location tempLocation =
                switch(locationType.toLowerCase().trim()) {
                    case "place", "city" -> new City();
                    case "region", "state", "district" -> new Region();
                    case "country" -> new Country();
                    default -> throw new IllegalArgumentException(locationType);
                };

            tempLocation.setName(locationName);
            tempLocation.setGeometry(
                new GeometryFactory().createPoint(new Coordinate(longitude, latitude))
            );
            geocodedLocations.add(tempLocation);
        }

        item.getArticle().setLocations(geocodedLocations);
        log.info(
            "[{}] >> PASSED >> {} out of {} locations geocoded and added to article.",
            item.getId().toString(),
            geocodedLocations.size(),
            rawLocations.size()
        );
        return CompletableFuture.completedFuture(item);
    }

    private String getMapboxLocationType(String locationType) {
        return switch(locationType.toLowerCase().trim()) {
            case "city" -> "place";
            case "state" -> "region";
            default -> locationType;
        };
    }
}