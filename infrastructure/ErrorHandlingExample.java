package dev.adeengineer.examples.infrastructure;

import dev.adeengineer.adentic.providers.infrastructure.DockerInfrastructureProvider;
import dev.adeengineer.exception.InfrastructureException;
import dev.adeengineer.infrastructure.model.ContainerSpec;
import dev.adeengineer.infrastructure.model.InfrastructureSpec;
import dev.adeengineer.infrastructure.model.ProvisioningResult;

/**
 * Example 7: Error Handling.
 *
 * <p>Demonstrates robust error handling for infrastructure failures.
 *
 * <p><b>Requirements:</b> Docker must be running.
 *
 * <p><b>Use Case:</b> Production systems that need graceful failure handling and recovery.
 *
 * @see InfrastructureException
 */
public final class ErrorHandlingExample {

    /**
     * Main method demonstrating error handling patterns.
     *
     * @param args command line arguments (unused)
     */
    public static void main(final String[] args) {
        System.out.println("Demonstrating error handling...\n");

        // Example 1: Handling provision failures gracefully
        demonstrateProvisionFailure();

        System.out.println("\n" + "=".repeat(60) + "\n");

        // Example 2: Handling null specification
        demonstrateNullSpecification();

        System.out.println("\n✓ Error handling examples complete!");
    }

    /** Demonstrates handling of provisioning failures with invalid container specs. */
    private static void demonstrateProvisionFailure() {
        System.out.println("Example 1: Handling provisioning failure\n");

        try (var provider = new DockerInfrastructureProvider()) {
            // Attempt to provision with invalid image
            final ContainerSpec invalidSpec = ContainerSpec.simple("invalid@@image::name", 8080);
            final InfrastructureSpec spec = InfrastructureSpec.singleContainer(invalidSpec);

            System.out.println("Attempting to provision invalid container...");
            final ProvisioningResult result = provider.provision(spec);

            if (!result.isSuccessful()) {
                System.err.println("✗ Provisioning failed (as expected)!");
                result.error().ifPresent(error -> System.err.println("  Error message: " + error));

                System.out.println("\nProvisioning messages:");
                result.messages().forEach(msg -> System.out.println("  - " + msg));

                // Check provider status after failure
                System.out.println("\nProvider status: " + provider.checkStatus());
            }

        } catch (InfrastructureException e) {
            System.err.println("✗ Infrastructure exception caught!");
            System.err.println("  Message: " + e.getMessage());
            System.err.println("  Error code: " + e.getErrorCode());

            // Handle specific error types
            switch (e.getErrorCode()) {
                case 14001 -> System.err.println("  → Provisioning failed - check Docker");
                case 14002 -> System.err.println("  → Teardown failed - manual cleanup needed");
                case 14003 -> System.err.println("  → Invalid spec - fix configuration");
                default -> System.err.println("  → Unknown infrastructure error");
            }

        } catch (Exception e) {
            System.err.println("✗ Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /** Demonstrates handling of null specification errors. */
    private static void demonstrateNullSpecification() {
        System.out.println("Example 2: Handling null specification\n");

        try (var provider = new DockerInfrastructureProvider()) {
            System.out.println("Attempting to provision with null spec...");
            provider.provision(null);

            System.err.println("✗ Should have thrown exception!");

        } catch (InfrastructureException e) {
            System.out.println("✓ Exception caught as expected!");
            System.out.println("  Message: " + e.getMessage());
            System.out.println("  Error code: " + e.getErrorCode());

        } catch (Exception e) {
            System.err.println("✗ Unexpected exception type: " + e.getClass().getName());
        }
    }

    private ErrorHandlingExample() {
        // Utility class
    }
}
