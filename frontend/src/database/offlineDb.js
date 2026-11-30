import Dexie from "dexie";

export const db = new Dexie("ClaimsManagementDB");

db.version(1).stores({
    claims: "++id, status, createdAt, idempotencyKey"
});