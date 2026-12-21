# Legal matter follow-up that survives a zero balance

The decision is simple: keep intake, signed-document delivery, and deadline follow-up in one service, while Infrai's account controls recharge the account before work stops and its email capability sends the notice after a recharge. The same `INFRAI_API_KEY` and the same `https://api.infrai.cc/v1` base URL are used for both capability groups, so a course team can teach the whole cutover from one small Java example.

This repository is written as a classroom-sized migration from manual top-ups plus pager alerts. The code shows the working path first: receive a matter, decide whether its deadline needs a follow-up, configure automatic recharge, then send a signed-document delivery message. It uses Java's standard HTTP client, so there is no SDK to install.

## Run the example

Set the account key and run the sample entry point:

```sh
export INFRAI_API_KEY="your-account-key"
javac -d out $(find src -name '*.java')
java -cp out com.example.legaltech.MatterFollowUpExample recipient@example.com
```

The recipient is an explicit command-line argument; use a verified test address when running the example.

The live path calls `account.autorecharge.configure`, reads `account.balance`, and sends with `email.send`. The key is read at process start; do not put it in source control. The service expects the successful response envelope and reports the returned message id for the delivery notice.

## What the lesson demonstrates

`MatterFollowUpService` keeps the domain decision independent from transport: a matter with a deadline inside the configured window becomes `FOLLOW_UP_REQUIRED`, while a later deadline remains `MONITORED`. This is the useful boundary for a learning product because students can test the rule without a network account, then inspect the exact REST requests in the client.

The email request uses `to`, `subject`, `body`, and the account default sender. The account setup sends `trigger_balance`, `recharge_amount`, and an `idempotency_key`; the same key makes retries of the write safe. Every response is decoded as `{ok, data, error, metadata}` before the HTTP status is interpreted, and a 429 honors `Retry-After` with exponential backoff.

## Cutover lesson plan

1. Record the incumbent pager rule and choose the deadline window in `MatterFollowUpService`.
2. Run the focused test, then configure automatic recharge with a small classroom account and observe the balance response.
3. Send one signed-document delivery to a test matter and confirm the returned `message_id`.
4. Switch the intake worker to this service, keeping the old manual top-up and pager path available for the agreed observation period.

Rollback is a configuration change: stop sending new matters to this service, route intake back to the incumbent path, and keep already-created matter records for later reconciliation. The Java service does not delete or revoke account credentials during cutover.

## Verify the business decision

The test input is a matter deadline two days away with a three-day follow-up window; the expected result is `FOLLOW_UP_REQUIRED`. Run:

```sh
javac -d out $(find src -name '*.java') && java -cp out com.example.legaltech.MatterFollowUpServiceTest
```

That command exercises the decision itself without requiring a live API key. The example entry point is the runnable integration-style path for an account that has `INFRAI_API_KEY` set.

## Files

`MatterFollowUpExample.java` is the explanatory entry point, `MatterFollowUpService.java` is the reusable domain module, and `InfraiClient.java` contains the small envelope-aware REST boundary.

## Going to production: Legal Matter Followup Java

The example above is intentionally minimal. A few things to wire up for real use: The details below apply to Legal Matter Followup Java.

**Account & key**

**Legal Matter Followup Java:** Sign in once at the [Infrai console](https://infrai.cc) for a key; the same key and wallet span every capability, from any language over HTTP. Top-ups, autorecharge and usage live in the docs: https://docs.infrai.cc.

**Legal Matter Followup Java: Email deliverability (required for real sending)**
- **Legal Matter Followup Java:** By default mail goes through a **shared** verified sender — fine for tests, but generic From + limited volume + shared reputation.
- **Legal Matter Followup Java:** For production, verify **your own** domain: `POST /v1/email/domain/verify` with `{"domain":"mail.yourco.com"}`, add the returned **SPF / DKIM / DMARC** DNS records, then send with `from: "you@mail.yourco.com"`.
- **Legal Matter Followup Java:** Use a dedicated subdomain and **warm it up** (ramp volume over days) to protect deliverability.
