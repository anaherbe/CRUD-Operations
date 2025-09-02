package main.java;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import main.java.domain.model.Post;

public class Application {
    ObjectMapper mapper = new ObjectMapper();

    public String writeObjectAsStringJson(Object object) throws JsonProcessingException {
        return mapper.writeValueAsString(object);
    }

    public Post fetchPost(Integer id) throws IOException {
        URL url = URI.create("https://jsonplaceholder.typicode.com/posts/" + id).toURL();
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("GET");

        try (var in = con.getInputStream()) {
            return mapper.readValue(in, Post.class);
        } finally {
            con.disconnect();
        }
    }

    public int createPost(Post post) throws IOException {
        URL url = URI.create("https://jsonplaceholder.typicode.com/posts").toURL();
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("POST");
        con.setDoOutput(true);
        con.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        con.setConnectTimeout(5000);
        con.setReadTimeout(5000);

        try (OutputStream os = con.getOutputStream();
             BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(os, "UTF-8"))) {
            writer.write(mapper.writeValueAsString(post));
            writer.flush();
        }

        con.connect();
        return con.getResponseCode();
    }

    public int updatePost(int postId, Post post) throws IOException {
        URL url = URI.create("https://jsonplaceholder.typicode.com/posts/" + postId).toURL();
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("PUT");
        con.setDoOutput(true);
        con.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        con.setConnectTimeout(5000);
        con.setReadTimeout(5000);

        try (OutputStream os = con.getOutputStream();
             BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(os, "UTF-8"))) {
            writer.write(mapper.writeValueAsString(post));
            writer.flush();
        }

        con.connect();
        return con.getResponseCode();
    }

    public int deletePost(int postId) throws IOException {
        URL url = URI.create("https://jsonplaceholder.typicode.com/posts/" + postId).toURL();
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("DELETE");
        con.setConnectTimeout(5000);
        con.setReadTimeout(5000);

        con.connect();
        return con.getResponseCode();
    }

    public static void main(String[] args) throws IOException {
        Application app = new Application();
        
        // Teste GET
        System.out.println("=== GET POST ===");
        Post post = app.fetchPost(1);
        System.out.println("Post recuperado: " + post);
        System.out.println("JSON: " + app.writeObjectAsStringJson(post));
        System.out.println();

        // Teste POST
        System.out.println("=== CREATE POST ===");
        Post novoPost = new Post(null, 12345, "Teste title", "teste body");
        int statusCode = app.createPost(novoPost);
        System.out.println("Status code POST: " + statusCode);
        System.out.println();

        // Teste PUT (Update completo)
        System.out.println("=== UPDATE POST (PUT) ===");
        Post postAtualizado = new Post(1, 999, "Título Atualizado", "Corpo atualizado do post");
        int putStatusCode = app.updatePost(1, postAtualizado);
        System.out.println("Status code PUT: " + putStatusCode);
        System.out.println();

        // Teste DELETE
        System.out.println("=== DELETE POST ===");
        int deleteStatusCode = app.deletePost(1);
        System.out.println("Status code DELETE: " + deleteStatusCode);
    }
}