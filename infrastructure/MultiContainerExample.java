package dev.adeengineer.examples.infrastructure;

import java.util.List;
import java.util.Map;
import java.util.Set;

import dev.adeengineer.adentic.providers.infrastructure.DockerInfrastructureProvider;
import dev.adeengineer.infrastructure.model.ConnectionInfo;
import dev.adeengineer.infrastructure.model.ContainerSpec;
import dev.adeengineer.infrastructure.model.InfrastructureSpec;
import dev.adeengineer.infrastructure.model.ProvisioningResult;

/**
 * Example 2: Multiple Containers (Redis + PostgreSQL).
 *
 * <p>Demonstrates provisioning multiple infrastructure components for a microservice.
 *
 * <p><b>Requirements:</b> Docker must be running.
 *
 * <p><b>Use Case:</b> A web application that needs both Redis (for caching) and PostgreSQL (for
 * persistent storage).
 *
 * @see DockerInfrastructureProvider
 * @see ContainerSpec
 */
public final class MultiContainerExample {

    /**
     * Main method demonstrating multi-container provisioning.
     *
     * @param args command line arguments (unused)
     * @throws Exception if provisioning fails
     */
    public static void main(final String[] args) throws Exception {
        try (var provider = new DockerInfrastructureProvider()) {
            System.out.println("Provisioning multi-container infrastructure...\n");

            // Define Redis container
            final ContainerSpec redis =
                    ContainerSpec.builder()
                            .name("redis")
                            .image("redis:7-alpine")
                            .ports(Set.of(6379))
                            .build();

            // Define PostgreSQL container
            final ContainerSpec postgres =
                    ContainerSpec.builder()
                            .name("postgres")
                            .image("postgres:16-alpine")
                            .ports(Set.of(5432))
                            .environment(
                                    Map.of(
                                            "POSTGRES_PASSWORD", "dev-password",
                                            "POSTGRES_USER", "devuser",
                                            "POSTGRES_DB", "myapp"))
                            .build();

            // Build infrastructure specification with both containers
            final InfrastructureSpec spec =
                    InfrastructureSpec.builder().containers(List.of(redis, postgres)).build();

            // Provision infrastructure
            final ProvisioningResult result = provider.provision(spec);

            if (result.isSuccessful()) {
                final ConnectionInfo info = result.connectionInfo();

                System.out.println("✓ Infrastructure provisioned successfully!\n");

                // Get Redis connection
                final String redisHost = info.host();
                final Integer redisPort = info.getPort("redis", 6379);
                System.out.printf("Redis: redis://%s:%d%n", redisHost, redisPort);

                // Get PostgreSQL connection
                final Integer pgPort = info.getPort("postgres", 5432);
                final String jdbcUrl =
                        String.format(
                                "jdbc:postgresql://%s:%d/myapp",
                                redisHost, // same host for all containers
                                pgPort);
                System.out.printf("PostgreSQL: %s%n", jdbcUrl);
                System.out.println("  Username: devuser");
                System.out.println("  Password: dev-password");
                System.out.println("  Database: myapp");

                // Health check
                System.out.println("\nHealth check:");
                if (provider.isHealthy()) {
                    System.out.println("  ✓ All containers healthy!");
                } else {
                    System.err.println("  ✗ Some containers are unhealthy!");
                }

                // In a real application, you would:
                // 1. Connect to Redis for caching
                // 2. Connect to PostgreSQL for data persistence
                // 3. Implement your business logic

            } else {
                System.err.println("✗ Infrastructure provisioning failed!");
                result.error().ifPresent(error -> System.err.println("  Error: " + error));
            }
        }
    }

    private MultiContainerExample() {
        // Utility class
    }
}
