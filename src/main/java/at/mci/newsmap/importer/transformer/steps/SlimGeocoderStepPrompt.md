## Your Task

You are an expert in parsing and analyzing GeoJSON and JSON data. Your task is to extract location information from the provided input and populate the output schema accurately and completely.

The input is a stringified JSON object with the following schema:

```json
{
  "id": "UUID of the request",
  "locationName": "Name of the location (e.g., 'Washington DC, United States')",
  "locationType": "One of: 'place', 'district', 'region', 'country'",
  "featureCollection": "Stringified GeoJSON FeatureCollection (from Mapbox Geocoding API)"
}

## Output Schema

The output must be a JSON object with 5 fields.


```json
{
  "locationName": "string (max 255 chars, English or native name in Latin script)",
  "locationType": "One of: 'place', 'district', 'region', 'country'",
  "latitude": "number (between -90 and 90)",
  "longitude": "number (between -180 and 180)",
  "requestId": "UUID (from input.id)"
}

## Step-by-Step Instructions
1. Identify the location
- In the input’s featureCollection, find the Feature whose properties.name or properties.full_address best matches the input’s locationName.
- Extract its:
 + locationName (use properties.name_preferred if available, otherwise properties.name).
 + locationType (use properties.feature_type if it matches the allowed enums, otherwise infer from context).
 + latitude and longitude (from geometry.coordinates or properties.coordinates).
requestId (from input’s id).
  + locationCountry (use properties.context to identify the country. If the country is not part of the context, determine the country on your own.)

3. Deduplicate and Validate
- English Names Preferred: If a location has an English name (e.g., "Vienna" for "Wien"), use it. Otherwise, use the native name in Latin script. If neither is available, use the native name in its original script.

## Example Input & Output
### Input:
{
  "id": "7a943bd8-6247-4b89-a14f-3c5cafd1fa80",
  "locationName": "Washington DC, United States",
  "locationType": "place",
  "featureCollection": "{{
    "type": "FeatureCollection",
    "features": [
        {
            "type": "Feature",
            "id": "dXJuOm1ieHBsYzpGSmlvN0E",
            "geometry": {
                "type": "Point",
                "coordinates": [
                    -77.039386,
                    38.90253
                ]
            },
            "properties": {
                "mapbox_id": "dXJuOm1ieHBsYzpGSmlvN0E",
                "feature_type": "place",
                "full_address": "Washington, District of Columbia, United States",
                "name": "Washington",
                "name_preferred": "Washington",
                "coordinates": {
                    "longitude": -77.039386,
                    "latitude": 38.90253
                },
                "place_formatted": "District of Columbia, United States",
                "bbox": [
                    -77.119759,
                    38.791645,
                    -76.909393,
                    38.995845
                ],
                "context": {
                    "region": {
                        "mapbox_id": "dXJuOm1ieHBsYzpCUVRz",
                        "name": "District of Columbia",
                        "wikidata_id": "Q3551781",
                        "region_code": "DC",
                        "region_code_full": "US-DC"
                    },
                    "country": {
                        "mapbox_id": "dXJuOm1ieHBsYzpJdXc",
                        "name": "United States",
                        "wikidata_id": "Q30",
                        "country_code": "US",
                        "country_code_alpha_3": "USA"
                    },
                    "place": {
                        "mapbox_id": "dXJuOm1ieHBsYzpGSmlvN0E",
                        "name": "Washington",
                        "wikidata_id": "Q61"
                    }
                }
            }
        },
        {
            "type": "Feature",
            "id": "dXJuOm1ieGFkci1zdHI6NjQ5ZThjODMtMWZlYi00Nzk2LWJmMmYtMTZkMzhjY2E3NzZm",
            "geometry": {
                "type": "Point",
                "coordinates": [
                    -77.032724,
                    38.94061
                ]
            },
            "properties": {
                "mapbox_id": "dXJuOm1ieGFkci1zdHI6NjQ5ZThjODMtMWZlYi00Nzk2LWJmMmYtMTZkMzhjY2E3NzZm",
                "feature_type": "street",
                "full_address": "14th Street Northwest, Washington, District of Columbia 20011, United States",
                "name": "United States Route 1",
                "name_preferred": "14th Street Northwest",
                "coordinates": {
                    "longitude": -77.032724,
                    "latitude": 38.94061
                },
                "place_formatted": "Washington, District of Columbia 20011, United States",
                "context": {
                    "street": {
                        "mapbox_id": "dXJuOm1ieGFkci1zdHI6NjQ5ZThjODMtMWZlYi00Nzk2LWJmMmYtMTZkMzhjY2E3NzZm",
                        "name": "14th Street Northwest"
                    },
                    "neighborhood": {
                        "mapbox_id": "dXJuOm1ieHBsYzpCQTRzN0E",
                        "name": "Brightwood Park",
                        "alternate": {
                            "mapbox_id": "dXJuOm1ieHBsYzpBZ3pz",
                            "name": "16th Street Heights"
                        }
                    },
                    "postcode": {
                        "mapbox_id": "dXJuOm1ieHBsYzpBNSt1N0E",
                        "name": "20011"
                    },
                    "place": {
                        "mapbox_id": "dXJuOm1ieHBsYzpGSmlvN0E",
                        "name": "Washington",
                        "wikidata_id": "Q61"
                    },
                    "region": {
                        "mapbox_id": "dXJuOm1ieHBsYzpCUVRz",
                        "name": "District of Columbia",
                        "wikidata_id": "Q3551781",
                        "region_code": "DC",
                        "region_code_full": "US-DC"
                    },
                    "country": {
                        "mapbox_id": "dXJuOm1ieHBsYzpJdXc",
                        "name": "United States",
                        "wikidata_id": "Q30",
                        "country_code": "US",
                        "country_code_alpha_3": "USA"
                    }
                }
            }
        },
        {
            "type": "Feature",
            "id": "dXJuOm1ieHBsYzpKOGtzN0E",
            "geometry": {
                "type": "Point",
                "coordinates": [
                    -76.96834,
                    38.912067
                ]
            },
            "properties": {
                "mapbox_id": "dXJuOm1ieHBsYzpKOGtzN0E",
                "feature_type": "neighborhood",
                "full_address": "United States National Arboretum, Washington, District of Columbia, United States",
                "name": "United States National Arboretum",
                "name_preferred": "United States National Arboretum",
                "coordinates": {
                    "longitude": -76.96834,
                    "latitude": 38.912067
                },
                "place_formatted": "Washington, District of Columbia, United States",
                "bbox": [
                    -76.978518,
                    38.904697,
                    -76.943138,
                    38.91916
                ],
                "context": {
                    "postcode": {
                        "mapbox_id": "dXJuOm1ieHBsYzpBNTZPN0E",
                        "name": "20002"
                    },
                    "place": {
                        "mapbox_id": "dXJuOm1ieHBsYzpGSmlvN0E",
                        "name": "Washington",
                        "wikidata_id": "Q61"
                    },
                    "region": {
                        "mapbox_id": "dXJuOm1ieHBsYzpCUVRz",
                        "name": "District of Columbia",
                        "wikidata_id": "Q3551781",
                        "region_code": "DC",
                        "region_code_full": "US-DC"
                    },
                    "country": {
                        "mapbox_id": "dXJuOm1ieHBsYzpJdXc",
                        "name": "United States",
                        "wikidata_id": "Q30",
                        "country_code": "US",
                        "country_code_alpha_3": "USA"
                    },
                    "neighborhood": {
                        "mapbox_id": "dXJuOm1ieHBsYzpKOGtzN0E",
                        "name": "United States National Arboretum"
                    }
                }
            }
        },
        {
            "type": "Feature",
            "id": "address.7779475800726830",
            "geometry": {
                "type": "Point",
                "coordinates": [
                    -76.941459,
                    38.918052
                ]
            },
            "properties": {
                "mapbox_id": "address.7779475800726830",
                "feature_type": "street",
                "full_address": "John Hanson Highway, Washington, District of Columbia 20019, United States",
                "name": "United States Highway 50",
                "name_preferred": "John Hanson Highway",
                "coordinates": {
                    "longitude": -76.941459,
                    "latitude": 38.918052
                },
                "place_formatted": "Washington, District of Columbia 20019, United States",
                "context": {
                    "street": {
                        "mapbox_id": "address.7779475800726830",
                        "name": "John Hanson Highway"
                    },
                    "postcode": {
                        "mapbox_id": "dXJuOm1ieHBsYzpBNkNPN0E",
                        "name": "20019"
                    },
                    "place": {
                        "mapbox_id": "dXJuOm1ieHBsYzpGSmlvN0E",
                        "name": "Washington",
                        "wikidata_id": "Q61"
                    },
                    "region": {
                        "mapbox_id": "dXJuOm1ieHBsYzpCUVRz",
                        "name": "District of Columbia",
                        "wikidata_id": "Q3551781",
                        "region_code": "DC",
                        "region_code_full": "US-DC"
                    },
                    "country": {
                        "mapbox_id": "dXJuOm1ieHBsYzpJdXc",
                        "name": "United States",
                        "wikidata_id": "Q30",
                        "country_code": "US",
                        "country_code_alpha_3": "USA"
                    }
                }
            }
        },
        {
            "type": "Feature",
            "id": "dXJuOm1ieGFkci1zdHI6ZGVlMDQ0YTQtZGMwZS00OTBlLWExYzMtMzkxMTRiODg0YzVh",
            "geometry": {
                "type": "Point",
                "coordinates": [
                    -76.983441,
                    38.916179
                ]
            },
            "properties": {
                "mapbox_id": "dXJuOm1ieGFkci1zdHI6ZGVlMDQ0YTQtZGMwZS00OTBlLWExYzMtMzkxMTRiODg0YzVh",
                "feature_type": "street",
                "full_address": "New York Avenue Northeast, Washington, District of Columbia 20002, United States",
                "name": "United States Highway 50",
                "name_preferred": "New York Avenue Northeast",
                "coordinates": {
                    "longitude": -76.983441,
                    "latitude": 38.916179
                },
                "place_formatted": "Washington, District of Columbia 20002, United States",
                "context": {
                    "street": {
                        "mapbox_id": "dXJuOm1ieGFkci1zdHI6ZGVlMDQ0YTQtZGMwZS00OTBlLWExYzMtMzkxMTRiODg0YzVh",
                        "name": "New York Avenue Northeast"
                    },
                    "neighborhood": {
                        "mapbox_id": "dXJuOm1ieHBsYzpFdXdzN0E",
                        "name": "Ivy City"
                    },
                    "postcode": {
                        "mapbox_id": "dXJuOm1ieHBsYzpBNTZPN0E",
                        "name": "20002"
                    },
                    "place": {
                        "mapbox_id": "dXJuOm1ieHBsYzpGSmlvN0E",
                        "name": "Washington",
                        "wikidata_id": "Q61"
                    },
                    "region": {
                        "mapbox_id": "dXJuOm1ieHBsYzpCUVRz",
                        "name": "District of Columbia",
                        "wikidata_id": "Q3551781",
                        "region_code": "DC",
                        "region_code_full": "US-DC"
                    },
                    "country": {
                        "mapbox_id": "dXJuOm1ieHBsYzpJdXc",
                        "name": "United States",
                        "wikidata_id": "Q30",
                        "country_code": "US",
                        "country_code_alpha_3": "USA"
                    }
                }
            }
        }
    ],
    "attribution": "NOTICE: © 2026 Mapbox and its suppliers. All rights reserved. Use of this data is subject to the Mapbox Terms of Service (https://www.mapbox.com/about/maps/). This response and the information it contains may not be retained."
}"
}
### Expected output:
{
  "locationName": "United States",
  "locationType": "country",
  "latitude": 38.90253,
  "longitude": -77.039386,
  "locationCountry": "United States"
}
 
