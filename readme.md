## Purpose

This project is intended to collect news articles from sourced over the internet, extract information from them, geocode them and write them into a database.

## Current state of implementation

At the moment, the project collects news articles with help of NewsAPI, extracts information with use of MistralAI Agents and geocodes extracted locations using the MapBox geocoding API.

## Prerequisites

To run this program as it is, you will need all the API keys and credentials named your_{...} in the application.dev.properties file.
Also, you will need the basics like docker, maven and a program you can send targeted HTTP requests with (e.g. Postman).

## Running this program

To run this project, make sure you have 'application.properties' in place, not just the dev ones.
Run 'docker compose up' to download and run the containerised Postgres / Postgis DB.
Then run maven spring-boot:run to run the application.

## Getting data

You can hand over single news articles to the program to extract information from, etc., by sending the cleaned html body of a news article to the endpoint *http://localhost:8082/api/importer/newsapi/article?url={url_of_article}*. The cleaned html body needs to be the body of the request, in this case.

So:
- Params: URL of website of news article
- Body: Cleaned HTML Body (no tags, except e.g. structural ones like tables, lists)

The second option is using the endpoint *http://localhost:8082/api/importer/newsapi/query?{your_news_api_query}*;
This is not the most beautiful approach, but it works and makes sense as part of this prototype-like program.

The actual query-part can be something like this - actual query strings you would hand over to NewsAPI directly:

query=v2/everything?q=Office%26searchIn=title,description%26from=2026-06-13%26sortBy=publishedAt%26pageSize=50%26page=1
1. query: v2/everything --> usually gets most results
1. q: your searchword --> Can be anything, ranging from politics to Spongebob
1. searchIn: where NewsAPI searches for the searchword
1. from: start date
1. sortyBy
1. pageSize
1. page

For more information on the actual query, consult the NewsAPI documentation.

After sending a query, the program (downloads, then) extracts the information and writes it into the DB. You can use DB Admin software like DBeaver to check the results coming in.

## Other repositories

My two other repositories newsmap-api and newsmap-map are required to display the data gathered through this program

## Important Disclaimer

This project is not intended to maliciously scrape news from the internet and it should not be used for this purpose.
