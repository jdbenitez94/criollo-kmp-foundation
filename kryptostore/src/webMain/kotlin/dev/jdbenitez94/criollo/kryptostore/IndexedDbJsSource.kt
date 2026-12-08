package dev.jdbenitez94.criollo.kryptostore

internal const val INDEXED_DB_INIT_FUNCTION: String = """() => {
    if (globalThis.__kryptostore_idb) return;

    function base64ToBytes(base64) {
        const binary = atob(base64);
        const bytes = new Uint8Array(binary.length);
        for (let i = 0; i < binary.length; i++) {
            bytes[i] = binary.charCodeAt(i);
        }
        return bytes;
    }

    function bytesToBase64(bytes) {
        let binary = '';
        for (let i = 0; i < bytes.length; i++) {
            binary += String.fromCharCode(bytes[i]);
        }
        return btoa(binary);
    }

    function openDb(databaseName, version, storeName, keyPath) {
        return new Promise((resolve, reject) => {
            const request = indexedDB.open(databaseName, version);
            request.onupgradeneeded = () => {
                const db = request.result;
                if (!db.objectStoreNames.contains(storeName)) {
                    db.createObjectStore(storeName, { keyPath });
                }
            };
            request.onsuccess = () => resolve(request.result);
            request.onerror = () => reject(request.error);
        });
    }

    function idbGet(db, storeName, key) {
        return new Promise((resolve, reject) => {
            const transaction = db.transaction(storeName, 'readonly');
            const request = transaction.objectStore(storeName).get(key);
            request.onsuccess = () => resolve(request.result !== undefined ? request.result : null);
            request.onerror = () => reject(request.error);
        });
    }

    function idbPut(db, storeName, value) {
        return new Promise((resolve, reject) => {
            const transaction = db.transaction(storeName, 'readwrite');
            transaction.oncomplete = () => resolve(true);
            transaction.onerror = () => reject(transaction.error);
            transaction.objectStore(storeName).put(value);
        });
    }

    const PROTO_DB_NAME = 'app-proto';
    const PROTO_STORE_NAME = 'stores';

    let protoDbPromise = null;

    function openProtoDb() {
        if (protoDbPromise == null) {
            protoDbPromise = openDb(PROTO_DB_NAME, 1, PROTO_STORE_NAME, 'id');
        }
        return protoDbPromise;
    }

    function protoBroadcast(name, version) {
        if (typeof BroadcastChannel === 'undefined') return;
        const channel = new BroadcastChannel('app-proto-sync');
        channel.postMessage({ name, version });
        channel.close();
    }

    function recordToBase64(record) {
        if (record == null) return null;
        if (record.bytes != null) return bytesToBase64(record.bytes);
        return record.bytesBase64 !== undefined ? record.bytesBase64 : null;
    }

    function lockResolvers() {
        let resolvers = globalThis.__appProtoLockResolvers;
        if (!resolvers) {
            resolvers = {};
            globalThis.__appProtoLockResolvers = resolvers;
        }
        return resolvers;
    }

    globalThis.__kryptostore_idb = {
        install: function() {},
        read: function(name) {
            return openProtoDb()
                .then((db) => idbGet(db, PROTO_STORE_NAME, name))
                .then((record) => recordToBase64(record));
        },
        write: function(name, payloadBase64) {
            return openProtoDb().then((db) =>
                idbGet(db, PROTO_STORE_NAME, name).then((record) => {
                    const currentVersion = (record && record.version !== undefined) ? record.version : 0;
                    return idbPut(db, PROTO_STORE_NAME, {
                        id: name,
                        version: currentVersion,
                        bytes: base64ToBytes(payloadBase64),
                        updatedAt: Date.now(),
                    }).then(() => currentVersion);
                })
            );
        },
        version: function(name) {
            return openProtoDb()
                .then((db) => idbGet(db, PROTO_STORE_NAME, name))
                .then((record) => (record && record.version !== undefined) ? record.version : 0);
        },
        incrementVersion: function(name) {
            return openProtoDb().then((db) =>
                idbGet(db, PROTO_STORE_NAME, name).then((record) => {
                    const currentVersion = (record && record.version !== undefined) ? record.version : 0;
                    const nextVersion = currentVersion + 1;
                    const bytes = (record && record.bytes !== undefined)
                        ? record.bytes
                        : ((record && record.bytesBase64 !== undefined) ? base64ToBytes(record.bytesBase64) : null);
                    return idbPut(db, PROTO_STORE_NAME, {
                        id: name,
                        version: nextVersion,
                        bytes: bytes,
                        updatedAt: Date.now(),
                    }).then(() => {
                        protoBroadcast(name, nextVersion);
                        return nextVersion;
                    });
                })
            );
        },
        lock: function(name) {
            const lockName = 'app-proto:' + name;
            if (!globalThis.navigator || !globalThis.navigator.locks) return Promise.resolve(true);
            const resolvers = lockResolvers();
            return new Promise((resolve, reject) => {
                navigator.locks.request(lockName, { mode: 'exclusive' }, () => {
                    resolve(true);
                    return new Promise((release) => {
                        resolvers[lockName] = release;
                    });
                }).catch(reject);
            });
        },
        tryLock: function(name) {
            const lockName = 'app-proto:' + name;
            if (!globalThis.navigator || !globalThis.navigator.locks) return Promise.resolve(true);
            const resolvers = lockResolvers();
            return new Promise((resolve, reject) => {
                navigator.locks.request(lockName, { mode: 'exclusive', ifAvailable: true }, (lock) => {
                    if (lock == null) {
                        resolve(false);
                        return;
                    }
                    resolve(true);
                    return new Promise((release) => {
                        resolvers[lockName] = release;
                    });
                }).catch(reject);
            });
        },
        unlock: function(name) {
            const lockName = 'app-proto:' + name;
            const resolvers = globalThis.__appProtoLockResolvers;
            if (!resolvers) return Promise.resolve(true);
            const resolver = resolvers[lockName];
            if (resolver) {
                resolver(true);
                delete resolvers[lockName];
            }
            return Promise.resolve(true);
        },
        subscribe: function(name, onUpdate) {
            if (typeof BroadcastChannel === 'undefined') return function() {};
            const channel = new BroadcastChannel('app-proto-sync');
            channel.onmessage = function(event) {
                if (event && event.data && event.data.name === name) {
                    onUpdate();
                }
            };
            return function() {
                channel.close();
            };
        }
    };
}"""

internal const val INDEXED_DB_INIT_SCRIPT: String = "($INDEXED_DB_INIT_FUNCTION)()"
