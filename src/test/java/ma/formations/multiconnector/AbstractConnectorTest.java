package ma.formations.multiconnector;

import org.springframework.boot.test.context.SpringBootTest;

/**
 * Configuration commune : les tests partagent un seul contexte Spring et une seule base H2.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {"grpc.server.port=-1", "grpc.server.in-process-name=bank-test"})
abstract class AbstractConnectorTest {
}
