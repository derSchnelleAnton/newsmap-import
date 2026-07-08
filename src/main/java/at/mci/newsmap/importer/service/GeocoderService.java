package at.mci.newsmap.importer.service;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

@Service
public class GeocoderService {
    private HttpService httpService;
    private String baseUrl;
    private String apiKey;

    @Autowired
    public GeocoderService(
        HttpService httpService,
        @Qualifier("geocoderServiceBaseUrl") String baseUrl,
        @Qualifier("geocoderServiceApiKey") String apiKey
    ) {
        this.httpService = httpService;
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
    }

    public String get(String locationName) {
        String url = new StringBuilder()
            .append(baseUrl)
            .append("?q=")
            .append(locationName)
            .append(".geojson")
            .append("&access_token=")
            .append(apiKey).toString();

        Request request = new Request.Builder()
            .url(url)
            .get()
            .build();

        try (Response response = httpService.execute(request)) {
            if (!response.isSuccessful()) {
                throw new RuntimeException("Request to Geocoding API wass not successful.");
            }

            try (ResponseBody responseBody = response.body()) {
                if (responseBody == null) {
                    throw new RuntimeException("Response body was empty.");
                }
                return responseBody.string();
            }
            
        } catch (IOException e) {
            throw new RuntimeException("Ran into error while executing request. Message: " + e.getMessage());
        }
    }
}
