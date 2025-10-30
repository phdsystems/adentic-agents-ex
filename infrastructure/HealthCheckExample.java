package dev.adeengineer.examples.infrastructure;

import java.util.concurrent.TimeUnit;

import dev.adeengineer.adentic.providers.infrastructure.DockerInfrastructureProvider;
import dev.adeengineer.infrastructure.model.InfrastructureSpec;
import dev.adeengineer.infrastructure.model.InfrastructureStatus;
import dev.adeengineer.infrastructure.model.ProvisioningResult;

/**
 * Example 6: Health Checks and Status Monitoring.
 *
 * <p>Demonstrates monitoring infrastructure health and status throughout the lifecycle.
 *
 * <p><b>Requirements:</b> Docker must be running.
 *
 * <p><b>Use Case:</b> Production systems that need to monitor infrastructure health and react to
 * degraded states.
 *
 * @see DockerInfrastructureProvider#isHealthy()
 * @see DockerInfrastructureProvider#checkStatus()
 */
public final class HealthCheckExample {

    /**
     * Main method demonstrating health checks and status monitoring.
     *
     * @param args command line arguments (unused)
     * @throws Exception if monitoring fails
     */
    public static void main(final String[] args) throws Exception {
        try (var provider = new DockerInfrastructureProvider()) {
            // Initial status should be NOT_PROVISIONED
            System.out.println("Initial status: " + provider.checkStatus());
            System.out.println("Initial health: " + provider.isHealthy() + "\n");

            // Provision infrastructure
            System.out.println("Provisioning Redis...");
            final ProvisioningResult result = provider.provision(InfrastructureSpec.redis());

            // Check final status
            System.out.println("Provisioning status: " + result.status());
            System.out.println("Provider status: " + provider.checkStatus() + "\n");

            // Continuous health monitoring
            System.out.println("Starting health monitoring (5 checks)...");
            for (int i = 0; i < 5; i++) {
                final boolean healthy = provider.isHealthy();
                final InfrastructureStatus status = provider.checkStatus();

                System.out.printf(
                        "  Check %d: %s | Status: %s%n",
                        i + 1, healthy ? "✓ Healthy" : "✗ Unhealthy", status);

                if (!healthy) {
                    System.err.println("    ⚠ Infrastructure unhealthy! Taking action...");
                    // In production, you might:
                    // - Send alerts
                    // - Attempt recovery
                    // - Failover to backup infrastructure
                }

                TimeUnit.SECONDS.sleep(1);
            }

            // Manual teardown (optional, auto-cleanup on close)
            System.out.println("\nTearing down infrastructure...");
            provider.teardown();
            System.out.println("After teardown: " + provider.checkStatus());
            System.out.println("After teardown health: " + provider.isHealthy());

            System.out.println("\n✓ Health monitoring example complete!");
        }
    }

    private HealthCheckExample() {
        // Utility class
    }
}
