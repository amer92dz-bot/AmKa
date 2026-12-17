const fs = require('fs');
const path = require('path');
const crypto = require('node:crypto');
const { test, describe, before, after, beforeEach } = require('node:test');
const assert = require('node:assert/strict');
const {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails,
} = require('@firebase/rules-unit-testing');
const {
  doc,
  getDoc,
  setDoc,
  updateDoc,
  deleteDoc,
  getDocs,
  collection,
  query,
  where,
  limit,
  writeBatch,
  runTransaction,
  serverTimestamp,
  Bytes,
} = require('firebase/firestore');

const PROJECT_ID = 'amka-stage-c-rules-verify';
const RULES_PATH = path.resolve(__dirname, '..', 'firestore.rules');

let testEnv;

function freshAuthTimeSec() {
  return Math.floor(Date.now() / 1000);
}

function authCtx(uid, authTimeSec = freshAuthTimeSec()) {
  return testEnv.authenticatedContext(uid, { auth_time: authTimeSec });
}

function normalizeSearchText(raw) {
  return raw
    .replace(/[\u064B-\u065F\u0670\u0640]/g, '')
    .replace(/[\u0623\u0625\u0622\u0671]/g, '\u0627')
    .replace(/\u0649/g, '\u064A')
    .replace(/\u0629/g, '\u0647')
    .replace(/\u0624/g, '\u0648')
    .replace(/\u0626/g, '\u064A')
    .toLowerCase()
    .replace(/\s+/g, ' ')
    .trim();
}

function computeEmailHash(rawEmail) {
  return crypto
    .createHash('sha256')
    .update(rawEmail.trim().toLowerCase(), 'utf8')
    .digest('hex');
}

function validUserPayload(uid, status = 'pending', overrides = {}) {
  const firstName = overrides.firstName || 'Test';
  const lastName = overrides.lastName || uid;
  const email = overrides.email !== undefined ? overrides.email : `${uid}@example.com`;
  const base = {
    uid,
    firstName,
    lastName,
    username: uid.toLowerCase().replace(/[^a-z0-9_]/g, '_'),
    searchFirstName: normalizeSearchText(firstName),
    searchLastName: normalizeSearchText(lastName),
    searchFullName: normalizeSearchText(`${firstName} ${lastName}`),
    emailHash: computeEmailHash(email),
    status,
    hideOnlineStatus: false,
    hideLastSeen: false,
    registeredAt: serverTimestamp(),
    lastActivityAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  };
  const { email: _ignoredEmail, ...restOverrides } = overrides;
  return { ...base, ...restOverrides };
}

function fakeKyberPubB64(fillChar = 'K') {
  // Valid non-empty Base64 within <= 4096 limit (mirrors 1568-byte KYBER_1024 pub key ~2092 chars)
  return fillChar.repeat(2092);
}

function validKeyBundlePayload(uid, deviceId, keyVersion = 1, overrides = {}) {
  return {
    uid,
    deviceId,
    registrationId: 12345,
    identityKeyPubB64: 'BQ' + 'A'.repeat(42),
    signedPreKeyId: keyVersion,
    signedPreKeyPubB64: 'BQ' + 'B'.repeat(42),
    signedPreKeySigB64: 'C'.repeat(88),
    kyberPreKeyId: keyVersion,
    kyberPreKeyPubB64: fakeKyberPubB64('K'),
    kyberPreKeySigB64: 'D'.repeat(88),
    keyVersion,
    updatedAt: serverTimestamp(),
    ...overrides,
  };
}

async function seedApprovedUser(uid, deviceId = `and_${uid}_1`, profileOverrides = {}) {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    const firstName = profileOverrides.firstName || 'Family';
    const lastName = profileOverrides.lastName || uid;
    const email = profileOverrides.email !== undefined ? profileOverrides.email : `${uid}@example.com`;
    const username = profileOverrides.username || uid.toLowerCase().replace(/[^a-z0-9_]/g, '_');
    const { email: _ignoredEmail, ...restOverrides } = profileOverrides;
    await setDoc(doc(db, 'users', uid), {
      uid,
      firstName,
      lastName,
      username,
      searchFirstName: normalizeSearchText(firstName),
      searchLastName: normalizeSearchText(lastName),
      searchFullName: normalizeSearchText(`${firstName} ${lastName}`),
      emailHash: computeEmailHash(email),
      status: 'approved',
      hideOnlineStatus: false,
      hideLastSeen: false,
      registeredAt: serverTimestamp(),
      lastActivityAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
      ...restOverrides,
    });
    await setDoc(doc(db, 'users', uid, 'private', 'info'), {
      email,
      phoneNumber: '',
      phoneVerified: false,
      updatedAt: serverTimestamp(),
    });
    await setDoc(doc(db, 'usernames', username), { uid });
    await setDoc(doc(db, 'securityState', uid), {
      uid,
      bindingSeq: 1,
      keyVersion: 1,
      activeDeviceId: deviceId,
      accountDeleted: false,
      updatedAt: serverTimestamp(),
    });
    await setDoc(doc(db, 'users', uid, 'private', 'deviceBinding'), {
      activeDeviceId: deviceId,
      deviceLabel: 'Pixel Test',
      bindingSeq: 1,
      boundAt: serverTimestamp(),
    });
    await setDoc(doc(db, 'keyBundles', uid), validKeyBundlePayload(uid, deviceId, 1));
    await setDoc(doc(db, 'keyBundles', uid, 'oneTimePreKeys', '100001'), {
      keyId: 100001,
      keyVersion: 1,
      publicKeyB64: 'BQ' + 'E'.repeat(42),
      status: 'available',
      createdAt: serverTimestamp(),
    });
  });
}

describe('Stage C PQXDH keyBundles & Encrypted Relay Firestore Rules', () => {
  before(async () => {
    const [host, portStr] = (process.env.FIRESTORE_EMULATOR_HOST || '127.0.0.1:8787').split(':');
    testEnv = await initializeTestEnvironment({
      projectId: PROJECT_ID,
      firestore: {
        host,
        port: Number(portStr),
        rules: fs.readFileSync(RULES_PATH, 'utf8'),
      },
    });
  });

  after(async () => {
    if (testEnv) await testEnv.cleanup();
  });

  beforeEach(async () => {
    await testEnv.clearFirestore();
  });

  test('1. Atomic registration succeeds with valid PQXDH Kyber fields and rejects missing/empty/oversized/extra fields', async () => {
    const dbAlice = authCtx('alice').firestore();

    // Missing kyberPreKeyPubB64 -> FAIL
    {
      const batch = writeBatch(dbAlice);
      batch.set(doc(dbAlice, 'users', 'alice'), validUserPayload('alice'));
      batch.set(doc(dbAlice, 'usernames', 'alice'), { uid: 'alice' });
      batch.set(doc(dbAlice, 'securityState', 'alice'), {
        uid: 'alice',
        bindingSeq: 1,
        keyVersion: 1,
        activeDeviceId: 'and_a1',
        accountDeleted: false,
        updatedAt: serverTimestamp(),
      });
      batch.set(doc(dbAlice, 'users', 'alice', 'private', 'deviceBinding'), {
        activeDeviceId: 'and_a1',
        deviceLabel: 'Pixel',
        bindingSeq: 1,
        boundAt: serverTimestamp(),
      });
      const badBundle = validKeyBundlePayload('alice', 'and_a1', 1);
      delete badBundle.kyberPreKeyPubB64;
      batch.set(doc(dbAlice, 'keyBundles', 'alice'), badBundle);
      await assertFails(batch.commit());
    }

    // Empty kyberPreKeySigB64 or oversized kyberPreKeyPubB64 (> 4096) or leaked private key field -> FAIL
    for (const badOverride of [
      { kyberPreKeySigB64: '' },
      { kyberPreKeyPubB64: '' },
      { kyberPreKeyPubB64: 'K'.repeat(4097) },
      { kyberPreKeySigB64: 'S'.repeat(257) },
      { kyberPreKeyId: 'not-an-int' },
      { identityKeyPairB64: 'PRIVATE_KEY_LEAK' },
      { sessionRecordB64: 'SESSION_KEY_LEAK' },
    ]) {
      const batch = writeBatch(dbAlice);
      batch.set(doc(dbAlice, 'users', 'alice'), validUserPayload('alice'));
      batch.set(doc(dbAlice, 'usernames', 'alice'), { uid: 'alice' });
      batch.set(doc(dbAlice, 'securityState', 'alice'), {
        uid: 'alice',
        bindingSeq: 1,
        keyVersion: 1,
        activeDeviceId: 'and_a1',
        accountDeleted: false,
        updatedAt: serverTimestamp(),
      });
      batch.set(doc(dbAlice, 'users', 'alice', 'private', 'deviceBinding'), {
        activeDeviceId: 'and_a1',
        deviceLabel: 'Pixel',
        bindingSeq: 1,
        boundAt: serverTimestamp(),
      });
      batch.set(
        doc(dbAlice, 'keyBundles', 'alice'),
        validKeyBundlePayload('alice', 'and_a1', 1, badOverride),
      );
      await assertFails(batch.commit());
    }

    // Valid atomic PQXDH registration -> SUCCEED
    {
      const batch = writeBatch(dbAlice);
      batch.set(doc(dbAlice, 'users', 'alice'), validUserPayload('alice'));
      batch.set(doc(dbAlice, 'usernames', 'alice'), { uid: 'alice' });
      batch.set(doc(dbAlice, 'securityState', 'alice'), {
        uid: 'alice',
        bindingSeq: 1,
        keyVersion: 1,
        activeDeviceId: 'and_a1',
        accountDeleted: false,
        updatedAt: serverTimestamp(),
      });
      batch.set(doc(dbAlice, 'users', 'alice', 'private', 'deviceBinding'), {
        activeDeviceId: 'and_a1',
        deviceLabel: 'Pixel',
        bindingSeq: 1,
        boundAt: serverTimestamp(),
      });
      batch.set(doc(dbAlice, 'keyBundles', 'alice'), validKeyBundlePayload('alice', 'and_a1', 1));
      await assertSucceeds(batch.commit());
    }
  });

  test('2. Ownership, approved-member read, anti-enumeration list denial, and blocked-user denial on keyBundles & OTKs', async () => {
    await seedApprovedUser('alice', 'and_a1');
    await seedApprovedUser('bob', 'and_b1');
    await testEnv.withSecurityRulesDisabled(async (ctx) => {
      const db = ctx.firestore();
      await setDoc(doc(db, 'users', 'pending_user'), validUserPayload('pending_user', 'pending'));
      await setDoc(doc(db, 'users', 'suspended_user'), validUserPayload('suspended_user', 'suspended'));
    });

    const dbAlice = authCtx('alice').firestore();
    const dbBob = authCtx('bob').firestore();
    const dbPending = authCtx('pending_user').firestore();
    const dbSuspended = authCtx('suspended_user').firestore();

    // Non-owner cannot overwrite or delete alice's keyBundle
    await assertFails(
      setDoc(doc(dbBob, 'keyBundles', 'alice'), validKeyBundlePayload('alice', 'and_a1', 1)),
    );
    await assertFails(deleteDoc(doc(dbBob, 'keyBundles', 'alice')));

    // Approved peer can get alice's keyBundle, pending & suspended cannot, and list is denied for ALL
    await assertSucceeds(getDoc(doc(dbBob, 'keyBundles', 'alice')));
    await assertFails(getDoc(doc(dbPending, 'keyBundles', 'alice')));
    await assertFails(getDoc(doc(dbSuspended, 'keyBundles', 'alice')));
    await assertFails(getDocs(collection(dbBob, 'keyBundles')));
    await assertFails(getDocs(collection(dbAlice, 'keyBundles')));

    // Alice blocks Bob -> Bob loses get access to keyBundle & OTK listing/claim immediately
    await assertSucceeds(
      setDoc(doc(dbAlice, 'users', 'alice', 'blocked', 'bob'), {
        targetUid: 'bob',
        createdAt: serverTimestamp(),
      }),
    );
    await assertFails(getDoc(doc(dbBob, 'keyBundles', 'alice')));
    await assertFails(getDoc(doc(dbBob, 'keyBundles', 'alice', 'oneTimePreKeys', '100001')));
    await assertFails(
      getDocs(
        query(
          collection(dbBob, 'keyBundles', 'alice', 'oneTimePreKeys'),
          where('status', '==', 'available'),
          where('keyVersion', '==', 1),
          limit(2),
        ),
      ),
    );
  });

  test('3. keyVersion & PQXDH rotation requires recent interactive auth, distinct deviceId, atomic securityState + securityAlert', async () => {
    await seedApprovedUser('alice', 'and_a1');

    // Same-device prekey refresh keeping keyVersion==1 & identityKeyPubB64 unchanged succeeds
    const dbAliceFresh = authCtx('alice', freshAuthTimeSec()).firestore();
    await assertSucceeds(
      updateDoc(
        doc(dbAliceFresh, 'keyBundles', 'alice'),
        validKeyBundlePayload('alice', 'and_a1', 1, {
          signedPreKeyId: 101,
          kyberPreKeyId: 101,
          kyberPreKeyPubB64: fakeKyberPubB64('M'),
        }),
      ),
    );

    // Tampering keyVersion==2 without device replacement batch fails
    await assertFails(
      updateDoc(
        doc(dbAliceFresh, 'keyBundles', 'alice'),
        validKeyBundlePayload('alice', 'and_a1', 2),
      ),
    );

    // Rotation with stale interactive auth (> 300s ago) fails
    const staleAuthDb = authCtx('alice', freshAuthTimeSec() - 400).firestore();
    {
      const batch = writeBatch(staleAuthDb);
      batch.update(doc(staleAuthDb, 'securityState', 'alice'), {
        uid: 'alice',
        bindingSeq: 2,
        keyVersion: 2,
        activeDeviceId: 'and_a2',
        previousDeviceId: 'and_a1',
        accountDeleted: false,
        updatedAt: serverTimestamp(),
      });
      batch.update(doc(staleAuthDb, 'users', 'alice', 'private', 'deviceBinding'), {
        activeDeviceId: 'and_a2',
        deviceLabel: 'Pixel New',
        bindingSeq: 2,
        previousDeviceId: 'and_a1',
        boundAt: serverTimestamp(),
      });
      batch.set(doc(staleAuthDb, 'users', 'alice', 'securityAlerts', 'alert_2'), {
        type: 'new_device_login',
        bindingSeq: 2,
        newDeviceId: 'and_a2',
        newDeviceLabel: 'Pixel New',
        acknowledged: false,
        createdAt: serverTimestamp(),
      });
      batch.update(
        doc(staleAuthDb, 'keyBundles', 'alice'),
        validKeyBundlePayload('alice', 'and_a2', 2, { identityKeyPubB64: 'BQ' + 'Z'.repeat(42) }),
      );
      await assertFails(batch.commit());
    }

    // Valid atomic device rotation with fresh interactive auth increments keyVersion 1 -> 2 and updates Kyber keyBundle
    {
      const batch = writeBatch(dbAliceFresh);
      batch.update(doc(dbAliceFresh, 'securityState', 'alice'), {
        uid: 'alice',
        bindingSeq: 2,
        keyVersion: 2,
        activeDeviceId: 'and_a2',
        previousDeviceId: 'and_a1',
        accountDeleted: false,
        updatedAt: serverTimestamp(),
      });
      batch.update(doc(dbAliceFresh, 'users', 'alice', 'private', 'deviceBinding'), {
        activeDeviceId: 'and_a2',
        deviceLabel: 'Pixel New',
        bindingSeq: 2,
        previousDeviceId: 'and_a1',
        boundAt: serverTimestamp(),
      });
      batch.set(doc(dbAliceFresh, 'users', 'alice', 'securityAlerts', 'alert_2'), {
        type: 'new_device_login',
        bindingSeq: 2,
        newDeviceId: 'and_a2',
        newDeviceLabel: 'Pixel New',
        acknowledged: false,
        createdAt: serverTimestamp(),
      });
      batch.update(
        doc(dbAliceFresh, 'keyBundles', 'alice'),
        validKeyBundlePayload('alice', 'and_a2', 2, {
          identityKeyPubB64: 'BQ' + 'Z'.repeat(42),
          kyberPreKeyPubB64: fakeKyberPubB64('N'),
        }),
      );
      await assertSucceeds(batch.commit());
    }

    const updatedSnap = await getDoc(doc(dbAliceFresh, 'keyBundles', 'alice'));
    assert.equal(updatedSnap.data().keyVersion, 2);
    assert.equal(updatedSnap.data().kyberPreKeyPubB64, fakeKyberPubB64('N'));
  });

  test('4. Complete Spark Relay lifecycle: OTK lease claim, ciphertext-only upload, recipient read, ack, and relay delete', async () => {
    await seedApprovedUser('alice', 'and_a1');
    await seedApprovedUser('bob', 'and_b1');
    await seedApprovedUser('carol', 'and_c1');

    const dbAlice = authCtx('alice').firestore();
    const dbBob = authCtx('bob').firestore();
    const dbCarol = authCtx('carol').firestore();

    // 4a. Alice lists max 2 OTKs and atomically claims 1 OTK + preKeyLease
    const otksSnap = await assertSucceeds(
      getDocs(
        query(
          collection(dbAlice, 'keyBundles', 'bob', 'oneTimePreKeys'),
          where('status', '==', 'available'),
          where('keyVersion', '==', 1),
          limit(2),
        ),
      ),
    );
    assert.equal(otksSnap.size, 1);

    await assertSucceeds(
      runTransaction(dbAlice, async (tx) => {
        const otkRef = doc(dbAlice, 'keyBundles', 'bob', 'oneTimePreKeys', '100001');
        const leaseRef = doc(dbAlice, 'keyBundles', 'bob', 'preKeyLeases', 'alice');
        const otk = await tx.get(otkRef);
        assert.equal(otk.data().status, 'available');
        tx.set(leaseRef, {
          senderUid: 'alice',
          activePreKeyId: 100001,
          claimSeq: 1,
          lastClaimedAt: serverTimestamp(),
        });
        tx.update(otkRef, {
          status: 'claimed',
          claimedByUid: 'alice',
          claimLeaseSeq: 1,
          claimedAt: serverTimestamp(),
        });
      }),
    );

    // 4b. Plaintext / private-key / session-key leaks in relay upload are REJECTED by rules
    const ciphertextBytes = Bytes.fromUint8Array(new Uint8Array(64).fill(0x5a));
    const msgId = 'msg-pqxdh-001';
    const expiresAtEpochMs = Date.now() + 7 * 24 * 60 * 60 * 1000;
    const validRelayDoc = {
      messageId: msgId,
      senderUid: 'alice',
      recipientUid: 'bob',
      conversationId: 'alice_bob',
      senderDeviceId: 'and_a1',
      signalMsgType: 3,
      ciphertext: ciphertextBytes,
      chunkCount: 0,
      status: 'ready',
      sentAt: serverTimestamp(),
      expiresAtEpochMs,
    };

    for (const badExtra of [
      { bodyText: 'plaintext leak' },
      { attachmentBytes: ciphertextBytes },
      { privateKey: 'secret' },
      { sessionKey: 'secret' },
    ]) {
      await assertFails(
        setDoc(doc(dbAlice, 'relay', 'bob', 'inbox', msgId), {
          ...validRelayDoc,
          ...badExtra,
        }),
      );
    }

    // Valid ciphertext-only relay upload succeeds
    await assertSucceeds(setDoc(doc(dbAlice, 'relay', 'bob', 'inbox', msgId), validRelayDoc));

    // Third-party Carol cannot read or delete Bob's relay message
    await assertFails(getDoc(doc(dbCarol, 'relay', 'bob', 'inbox', msgId)));
    await assertFails(deleteDoc(doc(dbCarol, 'relay', 'bob', 'inbox', msgId)));

    // Sender Alice cannot prematurely delete already-ready message before expiry
    await assertFails(deleteDoc(doc(dbAlice, 'relay', 'bob', 'inbox', msgId)));

    // 4c. Recipient Bob retrieves relay doc, writes deliveryAck, and deletes relay doc
    const bobReadSnap = await assertSucceeds(getDoc(doc(dbBob, 'relay', 'bob', 'inbox', msgId)));
    assert.equal(bobReadSnap.exists(), true);
    assert.equal(bobReadSnap.data().signalMsgType, 3);
    assert.equal(bobReadSnap.data().bodyText, undefined);

    const ackId = `${msgId}_bob_delivered`;
    await assertSucceeds(
      setDoc(doc(dbBob, 'deliveryAcks', 'alice', 'acks', ackId), {
        messageId: msgId,
        fromUid: 'bob',
        toUid: 'alice',
        ackType: 'delivered',
        createdAt: serverTimestamp(),
      }),
    );
    await assertSucceeds(deleteDoc(doc(dbBob, 'relay', 'bob', 'inbox', msgId)));

    // Sender Alice reads and deletes ack
    const aliceAckSnap = await assertSucceeds(
      getDoc(doc(dbAlice, 'deliveryAcks', 'alice', 'acks', ackId)),
    );
    assert.equal(aliceAckSnap.data().ackType, 'delivered');
    await assertSucceeds(deleteDoc(doc(dbAlice, 'deliveryAcks', 'alice', 'acks', ackId)));
  });

  test('5. Ephemeral liveLocations: enforces strict future create bounds <= 8h and blocks extending expiresAtEpochMs on update', async () => {
    await seedApprovedUser('alice', 'and_a1');
    await seedApprovedUser('bob', 'and_b1');
    const dbAlice = authCtx('alice').firestore();
    const dbBob = authCtx('bob').firestore();
    const sessionRefAlice = doc(dbAlice, 'liveLocations', 'alice_bob');
    const sessionRefBob = doc(dbBob, 'liveLocations', 'alice_bob');
    const ciphertextA = Bytes.fromUint8Array(new Uint8Array(64).fill(0x11));
    const ciphertextB = Bytes.fromUint8Array(new Uint8Array(64).fill(0x22));

    const maxDurationMs = 8 * 60 * 60 * 1000; // 28_800_000 ms

    // First creation with non-future expiresAtEpochMs must fail
    await assertFails(
      setDoc(sessionRefAlice, {
        senderUid: 'alice',
        recipientUid: 'bob',
        signalMsgType: 3,
        ciphertext: ciphertextA,
        expiresAtEpochMs: Date.now() - 5000,
        updatedAt: serverTimestamp(),
      }),
    );

    // First creation beyond 8h max duration must fail
    await assertFails(
      setDoc(sessionRefAlice, {
        senderUid: 'alice',
        recipientUid: 'bob',
        signalMsgType: 3,
        ciphertext: ciphertextA,
        expiresAtEpochMs: Date.now() + maxDurationMs + 60_000,
        updatedAt: serverTimestamp(),
      }),
    );

    // Legitimate first creation within allowed duration (1 hour) must succeed
    const initialExpiresAt = Date.now() + 60 * 60 * 1000;
    await assertSucceeds(
      setDoc(sessionRefAlice, {
        senderUid: 'alice',
        recipientUid: 'bob',
        signalMsgType: 3,
        ciphertext: ciphertextA,
        expiresAtEpochMs: initialExpiresAt,
        updatedAt: serverTimestamp(),
      }),
    );

    // Recipient can read active live-location document
    await assertSucceeds(getDoc(sessionRefBob));

    // Legitimate update rotating ciphertext while keeping expiresAtEpochMs unchanged must succeed
    await assertSucceeds(
      updateDoc(sessionRefAlice, {
        ciphertext: ciphertextB,
        expiresAtEpochMs: initialExpiresAt,
        updatedAt: serverTimestamp(),
      }),
    );

    // Attack: sender updates the same session pushing expiresAtEpochMs forward (even within 8h from now) -> MUST FAIL
    await assertFails(
      updateDoc(sessionRefAlice, {
        ciphertext: ciphertextB,
        expiresAtEpochMs: initialExpiresAt + 60 * 60 * 1000,
        updatedAt: serverTimestamp(),
      }),
    );

    // Legitimate delete (stopping share early) succeeds
    await assertSucceeds(deleteDoc(sessionRefAlice));

    // Updating an already-expired live-location session -> seed expired doc directly & reject extension/update
    await testEnv.withSecurityRulesDisabled(async (ctx) => {
      await setDoc(doc(ctx.firestore(), 'liveLocations', 'alice_bob'), {
        senderUid: 'alice',
        recipientUid: 'bob',
        signalMsgType: 3,
        ciphertext: ciphertextA,
        expiresAtEpochMs: Date.now() - 10_000,
        updatedAt: serverTimestamp(),
      });
    });
    await assertFails(
      updateDoc(sessionRefAlice, {
        ciphertext: ciphertextB,
        expiresAtEpochMs: Date.now() + 60 * 60 * 1000,
        updatedAt: serverTimestamp(),
      }),
    );
  });

  test('6. Hidden /users directory & /usernames uniqueness/lookup rules enforce least-privilege access', async () => {
    await seedApprovedUser('alice', 'and_a1');
    await seedApprovedUser('bob', 'and_b1');
    await seedApprovedUser('admin_u', 'and_adm_1');
    await testEnv.withSecurityRulesDisabled(async (ctx) => {
      const db = ctx.firestore();
      await setDoc(doc(db, 'admins', 'admin_u'), { role: 'owner' });
      await setDoc(doc(db, 'users', 'pending_user'), validUserPayload('pending_user', 'pending'));
      await setDoc(doc(db, 'usernames', 'pending_user'), { uid: 'pending_user' });
    });

    const dbAlice = authCtx('alice').firestore();
    const dbBob = authCtx('bob').firestore();
    const dbAdmin = authCtx('admin_u').firestore();
    const dbPending = authCtx('pending_user').firestore();
    const dbAnon = testEnv.unauthenticatedContext().firestore();

    // Approved members and admins CAN list/query /users (for contact search); pending & unauthenticated CANNOT
    await assertSucceeds(getDocs(collection(dbBob, 'users')));
    await assertFails(getDocs(collection(dbPending, 'users')));
    await assertFails(getDocs(collection(dbAnon, 'users')));
    await assertSucceeds(getDocs(collection(dbAdmin, 'users')));

    // NOBODY can list /usernames (no directory enumeration)
    await assertFails(getDocs(collection(dbBob, 'usernames')));
    await assertFails(getDocs(collection(dbAdmin, 'usernames')));

    // Approved member Bob can exact-get /usernames/alice & /users/alice; pending user cannot get /usernames/alice
    await assertSucceeds(getDoc(doc(dbBob, 'usernames', 'alice')));
    await assertSucceeds(getDoc(doc(dbBob, 'users', 'alice')));
    await assertFails(getDoc(doc(dbPending, 'usernames', 'alice')));

    // Bob cannot steal or delete Alice's /usernames/alice
    await assertFails(setDoc(doc(dbBob, 'usernames', 'alice'), { uid: 'bob' }));
    await assertFails(deleteDoc(doc(dbBob, 'usernames', 'alice')));

    // Valid transactional username swap for Alice succeeds; invalid uppercase username fails
    await assertFails(setDoc(doc(dbAlice, 'usernames', 'AliceNew'), { uid: 'alice' }));
    await assertSucceeds(
      runTransaction(dbAlice, async (tx) => {
        tx.delete(doc(dbAlice, 'usernames', 'alice'));
        tx.set(doc(dbAlice, 'usernames', 'alice_v2'), { uid: 'alice' });
        tx.update(doc(dbAlice, 'users', 'alice'), {
          username: 'alice_v2',
          updatedAt: serverTimestamp(),
        });
      }),
    );

    // After Alice blocks Bob, Bob loses read access to /usernames/alice_v2
    await assertSucceeds(
      setDoc(doc(dbAlice, 'users', 'alice', 'blocked', 'bob'), {
        targetUid: 'bob',
        createdAt: serverTimestamp(),
      }),
    );
    await assertFails(getDoc(doc(dbBob, 'usernames', 'alice_v2')));
  });

  test('7. Relay supports up to 24 encrypted chunks (0..23) and rejects chunk index >= 24', async () => {
    await seedApprovedUser('alice', 'and_a1');
    await seedApprovedUser('bob', 'and_b1');

    const dbAlice = authCtx('alice').firestore();
    const dbBob = authCtx('bob').firestore();
    const msgId = 'msg-attach-24';
    const expiresAtEpochMs = Date.now() + 7 * 24 * 60 * 60 * 1000;
    const headerBytes = Bytes.fromUint8Array(new Uint8Array(64).fill(0x3a));
    const chunkBytes = Bytes.fromUint8Array(new Uint8Array(256).fill(0x7c));

    await assertSucceeds(
      setDoc(doc(dbAlice, 'relay', 'bob', 'inbox', msgId), {
        messageId: msgId,
        senderUid: 'alice',
        recipientUid: 'bob',
        conversationId: 'alice_bob',
        senderDeviceId: 'and_a1',
        signalMsgType: 3,
        ciphertext: headerBytes,
        chunkCount: 24,
        status: 'uploading',
        sentAt: serverTimestamp(),
        expiresAtEpochMs,
      }),
    );

    for (let i = 0; i < 24; i++) {
      await assertSucceeds(
        setDoc(doc(dbAlice, 'relay', 'bob', 'inbox', msgId, 'chunks', String(i)), {
          chunkIndex: i,
          senderUid: 'alice',
          recipientUid: 'bob',
          data: chunkBytes,
          expiresAtEpochMs,
        }),
      );
    }

    // Index 24 (25th chunk) and chunkCount 25 must fail
    await assertFails(
      setDoc(doc(dbAlice, 'relay', 'bob', 'inbox', msgId, 'chunks', '24'), {
        chunkIndex: 24,
        senderUid: 'alice',
        recipientUid: 'bob',
        data: chunkBytes,
        expiresAtEpochMs,
      }),
    );
    await assertFails(
      setDoc(doc(dbAlice, 'relay', 'bob', 'inbox', 'msg-too-many-chunks'), {
        messageId: 'msg-too-many-chunks',
        senderUid: 'alice',
        recipientUid: 'bob',
        conversationId: 'alice_bob',
        senderDeviceId: 'and_a1',
        signalMsgType: 3,
        ciphertext: headerBytes,
        chunkCount: 25,
        status: 'uploading',
        sentAt: serverTimestamp(),
        expiresAtEpochMs,
      }),
    );

    // Publishing 24-chunk message succeeds (within lookup cap <= 4)
    await assertSucceeds(
      updateDoc(doc(dbAlice, 'relay', 'bob', 'inbox', msgId), {
        status: 'ready',
        sentAt: serverTimestamp(),
      }),
    );

    // Bob deletes all 24 chunks in batches <= 20 lookups and then deletes manifest
    {
      const del1 = writeBatch(dbBob);
      for (let i = 0; i < 16; i++) {
        del1.delete(doc(dbBob, 'relay', 'bob', 'inbox', msgId, 'chunks', String(i)));
      }
      await assertSucceeds(del1.commit());

      const del2 = writeBatch(dbBob);
      for (let i = 16; i < 24; i++) {
        del2.delete(doc(dbBob, 'relay', 'bob', 'inbox', msgId, 'chunks', String(i)));
      }
      del2.delete(doc(dbBob, 'relay', 'bob', 'inbox', msgId));
      await assertSucceeds(del2.commit());
    }
  });

  test('8. /appConfig/latest allows approved get, denies non-approved/list/non-owner write, validates https & sha256 on owner write', async () => {
    await seedApprovedUser('alice', 'and_a1');
    await seedApprovedUser('admin_u', 'and_adm_1');
    await testEnv.withSecurityRulesDisabled(async (ctx) => {
      const db = ctx.firestore();
      await setDoc(doc(db, 'admins', 'admin_u'), { role: 'owner' });
      await setDoc(doc(db, 'users', 'pending_user'), validUserPayload('pending_user', 'pending'));
      await setDoc(doc(db, 'users', 'suspended_user'), validUserPayload('suspended_user', 'suspended'));
    });

    const dbAlice = authCtx('alice').firestore();
    const dbAdmin = authCtx('admin_u').firestore();
    const dbPending = authCtx('pending_user').firestore();
    const dbSuspended = authCtx('suspended_user').firestore();
    const dbAnon = testEnv.unauthenticatedContext().firestore();

    const validAppConfig = {
      versionCode: 2,
      versionName: '1.1.0',
      downloadUrl: 'https://github.com/example/amka/releases/download/v1.1.0/amka-release.apk',
      sha256: 'a'.repeat(64),
      sizeBytes: 24_500_000,
      changelog: 'Bug fixes and performance improvements.',
      publishedAt: serverTimestamp(),
    };

    // Non-owner cannot write /appConfig/latest
    await assertFails(setDoc(doc(dbAlice, 'appConfig', 'latest'), validAppConfig));
    await assertFails(setDoc(doc(dbPending, 'appConfig', 'latest'), validAppConfig));

    // Owner write with non-https URL or invalid sha256 or bad versionCode/sizeBytes fails
    await assertFails(
      setDoc(doc(dbAdmin, 'appConfig', 'latest'), {
        ...validAppConfig,
        downloadUrl: 'http://insecure.example.com/amka.apk',
      }),
    );
    await assertFails(
      setDoc(doc(dbAdmin, 'appConfig', 'latest'), {
        ...validAppConfig,
        sha256: 'NOT-VALID-HEX',
      }),
    );
    await assertFails(
      setDoc(doc(dbAdmin, 'appConfig', 'latest'), {
        ...validAppConfig,
        sha256: 'A'.repeat(64), // uppercase rejected
      }),
    );
    await assertFails(
      setDoc(doc(dbAdmin, 'appConfig', 'latest'), {
        ...validAppConfig,
        versionCode: 0,
      }),
    );
    await assertFails(
      setDoc(doc(dbAdmin, 'appConfig', 'latest'), {
        ...validAppConfig,
        sizeBytes: -1,
      }),
    );

    // Owner write to another docId (not 'latest') fails
    await assertFails(setDoc(doc(dbAdmin, 'appConfig', 'beta'), validAppConfig));

    // Owner write with valid fields succeeds
    await assertSucceeds(setDoc(doc(dbAdmin, 'appConfig', 'latest'), validAppConfig));

    // Approved member can get /appConfig/latest
    const aliceSnap = await assertSucceeds(getDoc(doc(dbAlice, 'appConfig', 'latest')));
    assert.equal(aliceSnap.data().versionCode, 2);

    // Non-approved & unauthenticated cannot get /appConfig/latest
    await assertFails(getDoc(doc(dbPending, 'appConfig', 'latest')));
    await assertFails(getDoc(doc(dbSuspended, 'appConfig', 'latest')));
    await assertFails(getDoc(doc(dbAnon, 'appConfig', 'latest')));

    // Listing /appConfig is denied for everyone (even approved & admin)
    await assertFails(getDocs(collection(dbAlice, 'appConfig')));
    await assertFails(getDocs(collection(dbAdmin, 'appConfig')));

    // Deleting /appConfig/latest is denied even for admin
    await assertFails(deleteDoc(doc(dbAdmin, 'appConfig', 'latest')));
  });

  test('9. Expanded /users contact search: prefix/emailHash queries, schema validation, backfill, and private/info isolation', async () => {
    await seedApprovedUser('alice', 'and_a1', {
      firstName: 'Amina',
      lastName: 'Karim',
      email: 'Amina.Karim@Example.com',
    });
    await seedApprovedUser('bob', 'and_b1', {
      firstName: 'أحمد',
      lastName: 'يوسف',
      email: 'ahmed@example.com',
    });
    await testEnv.withSecurityRulesDisabled(async (ctx) => {
      await setDoc(doc(ctx.firestore(), 'users', 'pending_user'), validUserPayload('pending_user', 'pending'));
    });

    const dbAlice = authCtx('alice').firestore();
    const dbBob = authCtx('bob').firestore();
    const dbPending = authCtx('pending_user').firestore();
    const dbAnon = testEnv.unauthenticatedContext().firestore();

    // Approved member Alice can query by normalized prefix and exact emailHash
    const prefixSnap = await assertSucceeds(
      getDocs(
        query(
          collection(dbAlice, 'users'),
          where('searchFirstName', '>=', 'احم'),
          where('searchFirstName', '<=', 'احم\uf8ff'),
          limit(10),
        ),
      ),
    );
    assert.equal(prefixSnap.docs.some((d) => d.id === 'bob'), true);

    const emailSnap = await assertSucceeds(
      getDocs(
        query(
          collection(dbAlice, 'users'),
          where('emailHash', '==', computeEmailHash('ahmed@example.com')),
          limit(1),
        ),
      ),
    );
    assert.equal(emailSnap.docs.map((d) => d.id).includes('bob'), true);

    // Pending & unauthenticated queries on /users are denied
    await assertFails(
      getDocs(
        query(
          collection(dbPending, 'users'),
          where('emailHash', '==', computeEmailHash('ahmed@example.com')),
          limit(1),
        ),
      ),
    );
    await assertFails(
      getDocs(
        query(
          collection(dbAnon, 'users'),
          where('searchFirstName', '>=', 'am'),
          where('searchFirstName', '<=', 'am\uf8ff'),
          limit(10),
        ),
      ),
    );

    // Registration rejects missing search fields, invalid emailHash, or oversized search fields
    for (const badField of [
      { removeKey: 'searchFirstName' },
      { removeKey: 'emailHash' },
      { override: { emailHash: 'not-a-sha256-hex' } },
      { override: { emailHash: 'A'.repeat(64) } },
      { override: { searchFirstName: 'a'.repeat(61) } },
      { override: { searchLastName: 'b'.repeat(61) } },
      { override: { searchFullName: 'c'.repeat(121) } },
    ]) {
      const dbCarol = authCtx('carol').firestore();
      const payload = validUserPayload('carol');
      if (badField.removeKey) delete payload[badField.removeKey];
      if (badField.override) Object.assign(payload, badField.override);
      const batch = writeBatch(dbCarol);
      batch.set(doc(dbCarol, 'users', 'carol'), payload);
      batch.set(doc(dbCarol, 'usernames', 'carol'), { uid: 'carol' });
      batch.set(doc(dbCarol, 'securityState', 'carol'), {
        uid: 'carol',
        bindingSeq: 1,
        keyVersion: 1,
        activeDeviceId: 'and_c1',
        accountDeleted: false,
        updatedAt: serverTimestamp(),
      });
      batch.set(doc(dbCarol, 'users', 'carol', 'private', 'deviceBinding'), {
        activeDeviceId: 'and_c1',
        deviceLabel: 'Pixel',
        bindingSeq: 1,
        boundAt: serverTimestamp(),
      });
      batch.set(doc(dbCarol, 'keyBundles', 'carol'), validKeyBundlePayload('carol', 'and_c1', 1));
      await assertFails(batch.commit());
    }

    // Owner can update/backfill the 4 search fields on /users/{uid}
    await assertSucceeds(
      updateDoc(doc(dbBob, 'users', 'bob'), {
        searchFirstName: 'احمد',
        searchLastName: 'يوسف',
        searchFullName: 'احمد يوسف',
        emailHash: computeEmailHash('ahmed.updated@example.com'),
        updatedAt: serverTimestamp(),
      }),
    );

    // Raw email in users/{uid}/private/info stays strictly unreadable by other approved members
    await assertFails(getDoc(doc(dbAlice, 'users', 'bob', 'private', 'info')));
    await assertSucceeds(getDoc(doc(dbBob, 'users', 'bob', 'private', 'info')));
  });
});
