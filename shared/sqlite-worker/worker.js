import sqlite3InitModule from '@sqlite.org/sqlite-wasm';

const sqliteReady = sqlite3InitModule();
const databases = new Map();
const statements = new Map();
let nextId = 1;
let pending = Promise.resolve();

self.onmessage = ({ data: message }) => {
    pending = pending.then(() => handle(message));
};

async function handle({ id, data }) {
    try {
        const sqlite = await sqliteReady;
        const result = execute(sqlite, data);
        if (data.cmd !== 'close') self.postMessage({ id, data: result });
    } catch (error) {
        self.postMessage({ id, error: data.cmd + ': ' + String(error.message || error) });
    }
}

function execute(sqlite, data) {
    switch (data.cmd) {
        case 'open': {
            if (!sqlite.oo1.OpfsDb) throw new Error('Persistent browser storage is unavailable');
            const databaseId = nextId++;
            databases.set(databaseId, new sqlite.oo1.OpfsDb('/' + data.fileName, 'c'));
            return { databaseId };
        }
        case 'prepare': {
            const statement = databases.get(data.databaseId).prepare(data.sql);
            const statementId = nextId++;
            statements.set(statementId, statement);
            return {
                statementId,
                parameterCount: statement.parameterCount,
                columnNames: statement.columnCount > 0 ? statement.getColumnNames() : [],
            };
        }
        case 'step':
            return step(sqlite, statements.get(data.statementId), data.bindings);
        case 'close':
            close(data);
            return;
        default:
            throw new Error('Unsupported database command');
    }
}

function step(sqlite, statement, bindings) {
    statement.reset();
    if (bindings.length) statement.bind(bindings);
    const rows = [];
    let columnTypes = [];
    while (statement.step()) {
        if (!rows.length) {
            columnTypes = Array.from(
                { length: statement.columnCount },
                (_, index) => sqlite.capi.sqlite3_column_type(statement.pointer, index),
            );
        }
        rows.push(statement.get([]));
    }
    return { rows, columnTypes };
}

function close(data) {
    if (data.statementId != null) {
        statements.get(data.statementId)?.finalize();
        statements.delete(data.statementId);
    }
    if (data.databaseId != null) {
        databases.get(data.databaseId)?.close();
        databases.delete(data.databaseId);
    }
}
