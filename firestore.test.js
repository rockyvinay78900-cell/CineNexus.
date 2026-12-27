const { describe, it, before, after, beforeEach } = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails,
} = require('@firebase/rules-unit-testing');
const {
  doc,
  setDoc,
  getDoc,
  updateDoc,
  deleteDoc,
  collection,
  getDocs,
  serverTimestamp,
  Timestamp,
} = require('firebase/firestore');

const PROJECT_ID = 'gen-lang-client-0360837193';
const DATABASE_ID = 'ai-studio-android-cinenexu-7ba67190-87e5-4586-b5fe-8e7c72ee8b86';

let testEnv;

before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      host: '127.0.0.1',
      port: 8085,
      rules: fs.readFileSync('firestore.rules', 'utf8'),
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  await testEnv.clearFirestore();
});

function dbFor(uid) {
  return uid
    ? testEnv.authenticatedContext(uid).firestore({ databaseId: DATABASE_ID })
    : testEnv.unauthenticatedContext().firestore({ databaseId: DATABASE_ID });
}

describe('CineNexus Firestore Security Rules', () => {
  it('denies unauthenticated reads and writes everywhere', async () => {
    const anonDb = dbFor(null);
    await assertFails(getDoc(doc(anonDb, 'users/alice/watchlist/curated_1')));
    await assertFails(getDocs(collection(anonDb, 'users/alice/watchlist')));
    await assertFails(
      setDoc(doc(anonDb, 'users/alice/watchlist/curated_1'), {
        movieId: 'curated_1',
        title: 'RRR',
        year: 2022,
        language: 'Telugu',
        genres: ['Action', 'Drama'],
        posterUrl: '',
        rating: 8.8,
        isUpcoming: false,
        addedAt: serverTimestamp(),
      })
    );
  });

  it('allows owner to create, list, update, and delete watchlist items, but blocks cross-user access', async () => {
    const aliceDb = dbFor('alice');
    const bobDb = dbFor('bob');
    const ref = doc(aliceDb, 'users/alice/watchlist/curated_1');

    await assertSucceeds(
      setDoc(ref, {
        movieId: 'curated_1',
        title: 'RRR',
        year: 2022,
        language: 'Telugu',
        genres: ['Action', 'Drama'],
        posterUrl: 'https://example.com/rrr.jpg',
        rating: 8.8,
        isUpcoming: false,
        addedAt: serverTimestamp(),
      })
    );

    await assertSucceeds(getDoc(ref));
    await assertSucceeds(getDocs(collection(aliceDb, 'users/alice/watchlist')));

    await assertSucceeds(updateDoc(ref, { rating: 9.0 }));
    await assertFails(updateDoc(ref, { year: 2023 })); // year not in allowed update keys

    // Bob cannot read or write Alice's watchlist
    await assertFails(getDoc(doc(bobDb, 'users/alice/watchlist/curated_1')));
    await assertFails(getDocs(collection(bobDb, 'users/alice/watchlist')));
    await assertFails(deleteDoc(doc(bobDb, 'users/alice/watchlist/curated_1')));

    await assertSucceeds(deleteDoc(ref));
  });

  it('validates review rating bounds, future timestamps, and update immutability', async () => {
    const aliceDb = dbFor('alice');
    const reviewRef = doc(aliceDb, 'users/alice/reviews/rev_1');

    // Out-of-range rating fails
    await assertFails(
      setDoc(reviewRef, {
        movieId: 'curated_1',
        movieTitle: 'RRR',
        authorName: 'Alice',
        rating: 11,
        comment: 'Too high',
        helpfulCount: 0,
        createdAt: serverTimestamp(),
      })
    );

    // Future timestamp fails
    const futureTs = Timestamp.fromMillis(Date.now() + 3600_000);
    await assertFails(
      setDoc(reviewRef, {
        movieId: 'curated_1',
        movieTitle: 'RRR',
        authorName: 'Alice',
        rating: 9,
        comment: 'Future',
        helpfulCount: 0,
        createdAt: futureTs,
      })
    );

    // Valid review succeeds
    await assertSucceeds(
      setDoc(reviewRef, {
        movieId: 'curated_1',
        movieTitle: 'RRR',
        authorName: 'Alice',
        rating: 9,
        comment: 'Electrifying set pieces.',
        helpfulCount: 0,
        createdAt: serverTimestamp(),
      })
    );

    // Updating helpfulCount or comment succeeds
    await assertSucceeds(updateDoc(reviewRef, { helpfulCount: 1 }));
    // Mutating movieId fails
    await assertFails(updateDoc(reviewRef, { movieId: 'curated_2' }));
  });

  it('allows owner to manage helpfulVotes, upcomingAlerts, and smartFilters while rejecting arbitrary fields', async () => {
    const aliceDb = dbFor('alice');

    await assertSucceeds(
      setDoc(doc(aliceDb, 'users/alice/helpfulVotes/rev_1'), {
        reviewId: 'rev_1',
        movieId: 'curated_1',
        votedAt: serverTimestamp(),
      })
    );

    await assertSucceeds(
      setDoc(doc(aliceDb, 'users/alice/upcomingAlerts/curated_26'), {
        movieId: 'curated_26',
        title: 'Varanasi (SSMB29)',
        releaseDate: '2027-04-07',
        language: 'Telugu',
        posterUrl: '',
        hasTrailer: false,
        hasStreaming: false,
        lastCheckedAt: serverTimestamp(),
        trackedAt: serverTimestamp(),
      })
    );

    await assertSucceeds(
      updateDoc(doc(aliceDb, 'users/alice/upcomingAlerts/curated_26'), {
        hasTrailer: true,
        lastCheckedAt: serverTimestamp(),
      })
    );

    await assertSucceeds(
      setDoc(doc(aliceDb, 'users/alice/smartFilters/sf_1'), {
        filterId: 'sf_1',
        label: 'Tense Malayalam',
        query: 'tense malayalam thriller',
        genre: 'Thriller',
        language: 'Malayalam',
        minRating: 8.0,
        maxRuntime: 160,
        createdAt: serverTimestamp(),
      })
    );

    // Extra undeclared field rejected
    await assertFails(
      setDoc(doc(aliceDb, 'users/alice/smartFilters/sf_bad'), {
        filterId: 'sf_bad',
        label: 'Bad',
        query: 'bad',
        genre: '',
        language: '',
        minRating: 0,
        maxRuntime: 0,
        createdAt: serverTimestamp(),
        extraField: 'nope',
      })
    );
  });
});
