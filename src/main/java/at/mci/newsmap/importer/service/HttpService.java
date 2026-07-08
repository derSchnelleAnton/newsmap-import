package at.mci.newsmap.importer.service;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import lombok.NonNull;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

@Service
public class HttpService {
    private final OkHttpClient okHttpClient;

    @Autowired
    public HttpService(OkHttpClient okHttpClient) {
        this.okHttpClient = okHttpClient;
    }

    public Response execute(@NonNull Request request) throws IOException {
        return okHttpClient.newCall(request).execute();
    }
}
