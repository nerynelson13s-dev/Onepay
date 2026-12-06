const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_001";
const BOB_UID = "bob_uid_002";
const ADMIN_UID = "admin_uid_001";
const ADMIN_EMAIL = "nerynelson13s@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

function pastDate(msOffset = 2000) {
  return new Date(Date.now() - msOffset);
}

test("Unauthenticated user: denied across all collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("products").where("active", "==", true).get());
  await assertFails(unauth.collection("orders").where("userId", "==", ALICE_UID).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("support_tickets").where("userId", "==", ALICE_UID).get());
});

test("UserProfile & DeliveryAddress: owner create/update/query succeeds; cross-user & escalation fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();

  const ts = pastDate(5000);
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Alice Mateus",
      email: "alice@example.com",
      phone: "+244 923 111 222",
      province: "Luanda",
      defaultAddress: "Talatona, Condomínio Girassol",
      demoBalanceKz: 450000.0,
      accountStatus: "ACTIVE",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Partial profile update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      phone: "+244 923 999 888",
      updatedAt: pastDate(1000),
    })
  );

  // Reject self-suspension or ghost fields or future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      accountStatus: "SUSPENDED",
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      phone: "+244 923 000 000",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user read/list/write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());

  // Address subcollection CRUD
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("addresses").doc("addr_1").set({
      userId: ALICE_UID,
      label: "Casa",
      recipientName: "Alice Mateus",
      phone: "+244 923 999 888",
      province: "Luanda",
      municipality: "Belas",
      streetDetails: "Rua Direita da Samba, Casa 14",
      primaryAddress: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("addresses").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("addresses").get()
  );
});

test("Products: active query allowed for signed-in users; writes restricted to admin", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const spoofAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();

  const ts = pastDate(5000);
  const productPayload = {
    title: "iPhone 16 Pro 256GB",
    description: "Smartphone Apple desbloqueado internacional.",
    category: "Eletrónicos",
    storeName: "Apple Store US",
    originCountry: "EUA",
    priceUsd: 999.0,
    estimatedShippingUsd: 45.0,
    imageKey: "product_electronics",
    featured: true,
    active: true,
    stockStatus: "Disponível",
    createdAt: ts,
    updatedAt: ts,
  };

  // Non-admin & unverified-email spoof rejected
  await assertFails(aliceDb.collection("products").doc("prod_1").set(productPayload));
  await assertFails(spoofAdminDb.collection("products").doc("prod_1").set(productPayload));

  // Verified admin creates product
  await assertSucceeds(adminDb.collection("products").doc("prod_1").set(productPayload));

  // Customer filtered query succeeds; unfiltered list fails
  await assertSucceeds(aliceDb.collection("products").where("active", "==", true).get());
  await assertFails(aliceDb.collection("products").get());
});

test("Orders: customer creates initial order & queries own; admin advances status; cross-user & shortcuts fail", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();

  const ts = pastDate(5000);
  const orderPayload = {
    userId: ALICE_UID,
    customerName: "Alice Mateus",
    customerPhone: "+244 923 111 222",
    orderNumber: "EP1-2026-1001",
    productSummary: "iPhone 16 Pro 256GB",
    itemCount: 1,
    subtotalUsd: 999.0,
    serviceFeeUsd: 79.92,
    deliveryCostUsd: 45.0,
    totalUsd: 1123.92,
    exchangeRateKz: 925.0,
    totalKz: 1039626.0,
    paymentMethod: "SIMULATED_MULTICAIXA",
    paymentModeLabel: "Simulação de Protótipo (Sem valor real)",
    deliveryAddress: "Luanda, Talatona",
    status: "COMPRA_SOLICITADA",
    simulatedPaymentStatus: "SIMULADO_REGISTADO",
    trackingCode: "EP1-TRK-1001",
    demoRecord: true,
    createdAt: ts,
    updatedAt: ts,
  };

  // Customer cannot shortcut straight to ENTREGUE or PAGAMENTO_CONFIRMADO
  await assertFails(
    aliceDb.collection("orders").doc("ord_bad").set({
      ...orderPayload,
      status: "PAGAMENTO_CONFIRMADO",
    })
  );

  // Customer cannot inject @DocumentId `id` field
  await assertFails(
    aliceDb.collection("orders").doc("ord_bad_id").set({
      id: "ord_bad_id",
      ...orderPayload,
    })
  );

  // Valid order create succeeds
  await assertSucceeds(aliceDb.collection("orders").doc("ord_1").set(orderPayload));

  // Customer query aligned with userId succeeds; unfiltered list fails
  await assertSucceeds(aliceDb.collection("orders").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("orders").get());

  // Cross-user read/update fails
  await assertFails(bobDb.collection("orders").doc("ord_1").get());
  await assertFails(
    aliceDb.collection("orders").doc("ord_1").update({
      status: "ENTREGUE",
      updatedAt: pastDate(1000),
    })
  );

  // Admin lists all orders and advances status
  await assertSucceeds(adminDb.collection("orders").get());
  await assertSucceeds(
    adminDb.collection("orders").doc("ord_1").update({
      status: "PAGAMENTO_CONFIRMADO",
      simulatedPaymentStatus: "SIMULADO_CONFIRMADO_DEMO",
      trackingCode: "EP1-INTL-8891",
      updatedAt: pastDate(1000),
    })
  );
});

test("SupportTickets & PlatformConfig: customer creates & reads own; admin responds & manages config", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();

  const ts = pastDate(5000);
  await assertSucceeds(
    aliceDb.collection("support_tickets").doc("tkt_1").set({
      userId: ALICE_UID,
      customerName: "Alice Mateus",
      customerEmail: "alice@example.com",
      orderNumber: "EP1-2026-1001",
      category: "Dúvida de Pagamento",
      subject: "Prazo de envio para Luanda",
      description: "Gostaria de confirmar os dias estimados após envio.",
      status: "ABERTO",
      adminResponse: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("support_tickets").where("userId", "==", ALICE_UID).get()
  );
  await assertFails(bobDb.collection("support_tickets").doc("tkt_1").get());

  // Admin responds and resolves ticket
  await assertSucceeds(
    adminDb.collection("support_tickets").doc("tkt_1").update({
      status: "RESOLVIDO",
      adminResponse: "Prazo estimado entre 7 e 12 dias úteis para Luanda.",
      updatedAt: pastDate(1000),
    })
  );

  // Customer cannot edit resolved ticket
  await assertFails(
    aliceDb.collection("support_tickets").doc("tkt_1").update({
      description: "Tentativa após encerramento",
      updatedAt: pastDate(500),
    })
  );

  // PlatformConfig: admin updates, customer reads single doc
  await assertSucceeds(
    adminDb.collection("platform_config").doc("operations").set({
      exchangeRateKzPerUsd: 925.0,
      serviceFeePercent: 8.0,
      baseShippingUsd: 18.0,
      internationalShoppingEnabled: true,
      paymentsSimulationOnly: true,
      expansionCountries: "Angola (Ativo) • Namíbia, Moçambique, Cabo Verde (Planeado)",
      updatedAt: pastDate(1000),
    })
  );
  await assertSucceeds(aliceDb.collection("platform_config").doc("operations").get());
  await assertFails(
    aliceDb.collection("platform_config").doc("operations").update({
      exchangeRateKzPerUsd: 100.0,
      updatedAt: pastDate(500),
    })
  );
});
