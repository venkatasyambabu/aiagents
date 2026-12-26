# Agentic AI Human-in-the-Loop Customer Support

A Spring Boot customer-support demo that combines LangChain4j agents, an Ollama
chat model, database-backed order information, and human approval for actual
refunds. The main workflow can look up order, shipping, and refund information,
then select the appropriate agents to answer the customer's request.

## What the application does

The application exposes three HTTP GET endpoints:

| Endpoint | Required query parameter | Purpose |
| --- | --- | --- |
| `/api/ai-support` | `message` | General chat through the basic `SyamAIAgent`. |
| `/api/ai-support/order` | `message` | Order-focused assistant. It is instructed to use order information from the tools rather than inventing status. |
| `/api/ai-support/supervisor` | `request` | Agentic customer-support workflow. The supervisor selects agents and tools based on the request. |

All three endpoints return a text response. The HTTP method is `GET`; URL-encode
spaces and punctuation in query parameters (for example, a space is `%20`).

### Example requests

```text
http://localhost:8080/api/ai-support?message=Hello
http://localhost:8080/api/ai-support/order?message=What%20is%20the%20status%20of%20order%20ORD-1001%3F
http://localhost:8080/api/ai-support/supervisor?request=Track%20shipment%20for%20order%20ORD-1001
http://localhost:8080/api/ai-support/supervisor?request=Is%20order%20ORD-1001%20eligible%20for%20a%20refund%3F
```

Use the supervisor endpoint for multi-step requests that may need order lookup,
shipping lookup, refund eligibility, or a refund action. Responses depend on the
local model and the records in the database.

## Agents and supervisor workflow

The supervisor is configured in `AgentConfig` as a LangChain4j `SupervisorAgent`.
It receives the customer's request, chooses which registered subagent or action
to invoke, and shares data between those steps through agentic state. The
supervisor is configured with `SupervisorResponseStrategy.LAST`, so the last
agent/action result is returned.

Registered workflow components:

1. **`OrderAgent`** handles order-detail questions. It extracts the order ID and
   uses `OrderTools.getOrderStatus` to retrieve the matching order from H2. The
   result is stored as `orderDetails` for subsequent steps. `OrderTools` also
   exposes a cancellation tool; cancellation is rejected for orders whose
   status is `Shipped`.
2. **`RefundAgent`** uses the order details and `RefundTool` to look up the
   refund policy for the order's status. It returns a `RefundDecision`
   containing whether the order is eligible and the policy reason.
3. **`ShippingAgent`** uses `ShippingTools` to retrieve the carrier, tracking
   number, shipment status, current location, and estimated delivery date.
4. **`refundApproval`** is a human-in-the-loop step. It is intended to be used
   only when the customer asks to execute a refund and the refund agent has
   found the order eligible. Eligibility-only questions should not require
   approval. When approval is needed, the application prints the order and
   decision in its standard-input console and prompts for `APPROVE` or
   `REJECT`. Any response other than `APPROVE` is treated as rejection. The HTTP
   request waits while this prompt is being handled.
5. **`executeRefund`** is a non-AI action. It checks eligibility and approval
   again before changing data. It obtains the order ID from the retrieved
   `orderDetails`, marks payment as `REFUNDED`, changes order status to
   `CANCELLED`, clears the expected delivery date, and returns a result. It
   reports when a refund has already been completed.
6. **`ResponseAgent`** creates a customer-friendly response for informational
   requests using the order, shipping, and refund details. Its instructions
   prohibit inventing information or claiming a refund completed; the actual
   refund action returns its own result.

The eligibility and approval checks in `executeRefund` are deliberate
safeguards: the model's decision alone cannot execute a refund. `WorkflowSupportAgent`
and `DebugAgentListener` are present as supporting examples, but are not
registered in the active supervisor workflow.

### Other AI services

- **`SyamAIAgent`** backs the general `/api/ai-support` chat endpoint.
- **`OrderSupportAIAgent`** backs `/api/ai-support/order`. Its system message
  directs it to use order tools for real order information and to avoid
  inventing order status.

## Tools, services, and database

The `@Tool` methods are the bridge between the model and application logic:

- `OrderTools` delegates order lookups and cancellation to `OrderService`.
- `RefundTool` delegates policy lookups to `RefundService` and returns a
  structured `RefundDecision`.
- `ShippingTools` delegates tracking lookup to `ShippingService`.

The services use Spring Data JPA repositories to access these H2 tables:

| Entity/table | Information |
| --- | --- |
| `OrderEntity` / `orders` | Order ID, customer, product, order status, location, expected delivery, amount, and payment status. |
| `RefundPolicy` / `refund_policy` | Order status, eligibility, and policy explanation. |
| `ShipmentTracking` / `shipment_tracking` | Order ID, carrier, tracking number, shipment status, location, and estimated delivery. |

The schema is created/updated by Hibernate (`ddl-auto: update`). There are no
checked-in seed records or SQL initialization scripts, so the database starts
without demo orders, tracking records, or refund policies. Add the records your
requests need through the H2 console or another initialization method before
testing lookups. A missing order, policy, or shipment record results in an
application error rather than fabricated data.

## Configuration

The current settings are in `src/main/resources/application.yaml`:

| Setting | Current value | Notes |
| --- | --- | --- |
| HTTP port | `8080` (Spring Boot default) | Change with `server.port` if needed. |
| Ollama URL | `http://localhost:11434` | Ollama must be running and reachable from the application. |
| Ollama model | `llama3.1` | Must be available in the Ollama installation used by the app. |
| H2 JDBC URL | `jdbc:h2:mem:syamaiagents` | In-memory database; data is lost when the application stops. |
| H2 username/password | `sa` / blank | Current local-development credentials. |
| H2 console | enabled at `/h2-console` | Development convenience; do not expose publicly. |
| JPA schema mode | `update` | Hibernate creates or updates tables at startup. |

The H2 console login values are:

```text
URL:      http://localhost:8080/h2-console
JDBC URL: jdbc:h2:mem:syamaiagents
User:     sa
Password: (leave blank)
```

The console's default JDBC URL (`jdbc:h2:~/test`) is not this application's
database. Replace it with the configured in-memory JDBC URL above. The app must
be running while you use the console.

## Prerequisites

- JDK 21.
- Maven installed and available as `mvn`.
- Ollama installed and running locally (or reachable at the configured URL).
- The configured model downloaded into that Ollama instance:

  ```shell
  ollama pull llama3.1
  ```

On systems where Ollama is not already running as a service, start it with
`ollama serve`. Confirm the model is present with `ollama list`. No separate
database server is needed; H2 runs inside the application.

## Run the application

From the project root:

1. Start Ollama if it is not already running and pull the model as shown above.
2. Start the Spring Boot application:

   ```shell
   mvn spring-boot:run
   ```

3. Wait for the application to report that it has started. It listens on
   `http://localhost:8080` by default.
4. Call one of the API examples above. For an order or shipping lookup, first
   ensure the corresponding H2 records exist.
5. For a refund request that qualifies for execution, watch the application
   terminal for the approval prompt and enter `APPROVE` or `REJECT`.

Run the test suite with:

```shell
mvn test
```

## Project layout

```text
src/main/java/com/syamagents/
  agents/       Agent interfaces and their instructions
  config/       Agent beans, supervisor, approval, and refund execution
  controller/   HTTP API endpoints
  dto/          Structured refund decision returned by the refund agent
  model/        JPA entities
  repository/   Spring Data JPA repositories
  service/      Database-backed business operations and AI services
  tool/         Model-callable order, refund, and shipping operations
src/main/resources/
  application.yaml
```

## Safety and development notes

- The H2 database is in memory. Restarting the app clears its data.
- The H2 console is enabled for local development and has no configured
  password. Disable it before exposing the application beyond your machine.
- The API currently has no authentication or authorization configuration.
- The supervisor endpoint can trigger state-changing operations, including
  cancellation or refund execution. Do not expose it as a public service
  without adding appropriate access controls and safeguards.
- Ollama model responses and tool selection can vary. The Java services and
  `executeRefund` gate enforce the checks required before a refund is changed.

## Workflow images

<img width="1935" height="812" alt="AgenticScope Refund Workflow" src="src\main\resources\AI-Agent-Workflow\image.png" />
