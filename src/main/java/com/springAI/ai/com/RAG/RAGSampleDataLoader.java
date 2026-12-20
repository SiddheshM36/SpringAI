package com.springAI.ai.com.RAG;

import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RAGSampleDataLoader {

    private final VectorStore vectorStore;

    List<Document> documents = List.of(

            new Document("""
        Java Programming:
        Java is an object-oriented programming language.
        It supports platform independence through JVM bytecode execution.
        Java provides collections, multithreading, exception handling and garbage collection.
        Spring Boot is widely used for developing REST APIs and microservices.
        """),

            new Document("""
        Kubernetes:
        Kubernetes is a container orchestration platform.
        It manages deployment, scaling and availability of containerized applications.
        Pods are the smallest deployable units.
        Deployments manage replicas and rolling updates.
        Services provide stable network access to Pods.
        """),

            new Document("""
        Cricket:
        Cricket is a bat-and-ball sport played between two teams.
        Each team generally has eleven players.
        The three major formats are Test Cricket, One Day International and T20.
        The objective is to score more runs than the opposing team.
        """),

            new Document("""
        IPL:
        Indian Premier League is a professional T20 cricket league in India.
        Multiple franchises compete in the tournament.
        Each team plays league matches before the playoff stage.
        The tournament includes batting, bowling and fielding performances.
        """),

            new Document("""
        Artificial Intelligence:
        Artificial Intelligence enables machines to perform tasks that normally require human intelligence.
        Machine learning is a subset of AI.
        Generative AI can create text, images, audio and code.
        Large Language Models are commonly used in conversational AI applications.
        """),

            new Document("""
        Docker:
        Docker is a platform used to build, package and run applications inside containers.
        Docker images contain application code and dependencies.
        Containers provide isolated runtime environments.
        Docker Compose helps run multiple services together.
        """)
    );

    @PostConstruct
    public void saveDocumentsToVectorDB(){
        vectorStore.add(documents);
    }





}
