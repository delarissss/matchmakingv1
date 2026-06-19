package edu.rutmiit.demo.demorest.graphql.types;

public record PatchPlayerInputGql(
        String username,
        String region,
        Boolean isReady
) {}