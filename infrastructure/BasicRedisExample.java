package dev.adeengineer.examples.infrastructure;

import dev.adeengineer.adentic.providers.infrastructure.DockerInfrastructureProvider;
import dev.adeengineer.exception.InfrastructureException;
import dev.adeengineer.infrastructure.model.ConnectionInfo;
import dev.adeengineer.infrastructure.model.InfrastructureSpec;
import dev.adeengineer.infrastructure.model.ProvisioningResult;

/**
 * Example 1: Basic Redis Container Provisioning.
 *
 * <p>Demonstrates the simplest use case: provisioning a single Redis container for development.
 *
 * <p><b>Requirements:</b> Docker must be running.
 *
 * <p><b>Usage:</b>
 *
 * <pre>{@code
 * java -cp ... BasicRedisExample
 * }</pre>
 *
 * @see DockerInfrastructureProvider
 * @see InfrastructureSpec#redis()
 */
public final class BasicRedisExample {

    /**
     * Main method demonstrating basic Redis provisioning.
     *
     * @param args command line arguments (unused)
     * @throws InfrastructureException if provisioning fails
     */
    public static void main(final String[] args) throws InfrastructureException, Exception {
        // Create provider (try-with-resources ensures cleanup)
        try (var provider = new DockerInfrastructureProvider()) {
            // Provision Redis using convenience method
            final ProvisioningResult result = provider.provision(InfrastructureSpec.redis());

            if (result.isSuccessful()) {
                System.out.println("✓ Redis provisioned successfully!");

                // Get connection details
                final ConnectionInfo connInfo = result.connectionInfo();
                final String host = connInfo.host();
                final Integer port = connInfo.getPort("redis", 6379);

                System.out.printf("  Connect to Redis at %s:%d%n", host, port);
                System.out.println("  Status: " + result.status());

                // Display provisioning messages
                System.out.println("\nProvisioning messages:");
                result.messages().forEach(msg -> System.out.println("  - " + msg));

                // Demonstrate health check
                System.out.println(
                        "\nHealth check: " + (provider.isHealthy() ? "✓ Healthy" : "✗ Unhealthy"));

                // In a real application, you would use the Redis connection here
                // Example:
                // Jedis jedis = new Jedis(host, port);
                // jedis.set("key", "value");
                // String value = jedis.get("key");

            } else {
                System.err.println("✗ Redis provisioning failed!");
                result.error().ifPresent(error -> System.err.println("  Error: " + error));
            }
        } // Auto-cleanup on close
    }

    private BasicRedisExample() {
        // Utility class
    }
}
