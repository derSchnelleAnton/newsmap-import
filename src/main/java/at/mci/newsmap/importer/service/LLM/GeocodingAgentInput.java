package at.mci.newsmap.importer.service.LLM;

import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@Data
@RequiredArgsConstructor
public class GeocodingAgentInput {
    private final String id = UUID.randomUUID().toString();
    private final String locationName;
    private final String locationType;
    private final String featureCollection;
}
