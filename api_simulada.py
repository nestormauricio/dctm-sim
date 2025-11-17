from fastapi import FastAPI, HTTPException, UploadFile, File
import sqlite3
import os
from datetime import datetime
import shutil

app = FastAPI(title="Documentum Simulado")

DB_PATH = "repo.db"

print(">>> CARGANDO VERSION CORRECTA DE API_SIMULADA <<<")

print(">>> RUTAS CARGADAS:", [r.path for r in app.routes])


# -------------------------------------------------------
#  CREACIÓN DB
# -------------------------------------------------------
def inicializar_db():
    conn = sqlite3.connect(DB_PATH)
    cur = conn.cursor()

    cur.execute("""
        CREATE TABLE IF NOT EXISTS dm_document (
            r_object_id TEXT PRIMARY KEY,
            object_name TEXT NOT NULL,
            owner_name TEXT NOT NULL,
            r_creation_date TEXT,
            r_modify_date TEXT,
            r_version_label TEXT,
            content_path TEXT
        )
    """)

    cur.execute("""
        CREATE TABLE IF NOT EXISTS dm_workflow (
            workflow_id TEXT PRIMARY KEY,
            object_name TEXT NOT NULL,
            r_creator_name TEXT NOT NULL,
            r_creation_date TEXT,
            current_state TEXT,
            target_document TEXT
        )
    """)

    cur.execute("""
        CREATE TABLE IF NOT EXISTS dm_workitem (
            workitem_id TEXT PRIMARY KEY,
            workflow_id TEXT NOT NULL,
            performer TEXT NOT NULL,
            activity_name TEXT NOT NULL,
            status TEXT NOT NULL,
            r_creation_date TEXT,
            FOREIGN KEY (workflow_id) REFERENCES dm_workflow(workflow_id)
        )
    """)

    conn.commit()
    conn.close()

if not os.path.exists(DB_PATH):
    inicializar_db()

# -------------------------------------------------------
#  HOME
# -------------------------------------------------------
@app.get("/")
def home():
    return {"mensaje": "API Documentum Simulada Activa"}

# -------------------------------------------------------
#  LISTAR TODA LA DOCUMENTACIÓN
# -------------------------------------------------------
@app.get("/documents")
def listar_documentos():
    conn = sqlite3.connect(DB_PATH)
    conn.row_factory = sqlite3.Row
    cur = conn.cursor()

    docs = cur.execute("SELECT * FROM dm_document").fetchall()
    conn.close()

    return [dict(d) for d in docs]

# -------------------------------------------------------
#  OBTENER DOCUMENTO POR ID
# -------------------------------------------------------
@app.get("/document/{object_id}")
def get_document(object_id: str):
    conn = sqlite3.connect(DB_PATH)
    conn.row_factory = sqlite3.Row
    cur = conn.cursor()

    row = cur.execute(
        "SELECT * FROM dm_document WHERE r_object_id = ?", (object_id,)
    ).fetchone()

    conn.close()

    if not row:
        raise HTTPException(status_code=404, detail="Documento no encontrado")

    return dict(row)

# -------------------------------------------------------
#  CREAR DOCUMENTO
# -------------------------------------------------------
@app.post("/document/create")
def create_document(
    object_name: str,
    owner_name: str,
    content_file: UploadFile = File(...)
):
    new_id = f"obj-{int(datetime.now().timestamp())}"

    os.makedirs("files", exist_ok=True)
    file_location = f"files/{content_file.filename}"

    with open(file_location, "wb") as buffer:
        shutil.copyfileobj(content_file.file, buffer)

    now = datetime.now().isoformat()

    conn = sqlite3.connect(DB_PATH)
    cur = conn.cursor()

    cur.execute("""
        INSERT INTO dm_document
        (r_object_id, object_name, owner_name, r_creation_date, r_modify_date, r_version_label, content_path)
        VALUES (?, ?, ?, ?, ?, ?, ?)
    """, (new_id, object_name, owner_name, now, now, "1.0", file_location))

    conn.commit()
    conn.close()

    return {"status": "created", "object_id": new_id, "name": object_name}

# -------------------------------------------------------
#  INICIAR WORKFLOW
# -------------------------------------------------------
@app.post("/workflow/start")
def start_workflow(workflow_name: str, creator: str, target_document: str):

    wf_id = f"wf-{int(datetime.now().timestamp())}"
    now = datetime.now().isoformat()

    conn = sqlite3.connect(DB_PATH)
    cur = conn.cursor()

    cur.execute("""
        INSERT INTO dm_workflow
        (workflow_id, object_name, r_creator_name, r_creation_date, current_state, target_document)
        VALUES (?, ?, ?, ?, ?, ?)
    """, (wf_id, workflow_name, creator, now, "INICIADO", target_document))

    # Crear primer workitem
    wi_id = f"wi-{int(datetime.now().timestamp())}"

    cur.execute("""
        INSERT INTO dm_workitem
        (workitem_id, workflow_id, performer, activity_name, status, r_creation_date)
        VALUES (?, ?, ?, ?, ?, ?)
    """, (wi_id, wf_id, creator, "Revisión Inicial", "PENDIENTE", now))

    conn.commit()
    conn.close()

    return {
        "workflow_id": wf_id,
        "first_workitem": wi_id,
        "status": "workflow_started"
    }

# -------------------------------------------------------
#  OBTENER WORKFLOW DETALLADO
# -------------------------------------------------------
@app.get("/workflow/{workflow_id}")
def get_workflow(workflow_id: str):
    conn = sqlite3.connect(DB_PATH)
    conn.row_factory = sqlite3.Row
    cur = conn.cursor()

    wf = cur.execute(
        "SELECT * FROM dm_workflow WHERE workflow_id = ?", (workflow_id,)
    ).fetchone()

    items = cur.execute(
        "SELECT * FROM dm_workitem WHERE workflow_id = ? ORDER BY r_creation_date",
        (workflow_id,)
    ).fetchall()

    conn.close()

    if not wf:
        raise HTTPException(status_code=404, detail="Workflow no encontrado")

    return {
        "workflow": dict(wf),
        "workitems": [dict(i) for i in items]
    }

# -------------------------------------------------------
#  AVANZAR WORKITEM
# -------------------------------------------------------
@app.post("/workflow/advance/{workitem_id}")
def advance_workflow(workitem_id: str, performer: str):

    conn = sqlite3.connect(DB_PATH)
    conn.row_factory = sqlite3.Row
    cur = conn.cursor()

    wi = cur.execute(
        "SELECT * FROM dm_workitem WHERE workitem_id = ?", (workitem_id,)
    ).fetchone()

    if not wi:
        conn.close()
        raise HTTPException(status_code=404, detail="Workitem no encontrado")

    # Marcar completado
    cur.execute(
        "UPDATE dm_workitem SET status='COMPLETADO' WHERE workitem_id=?",
        (workitem_id,)
    )

    # Crear siguiente paso (simulado)
    new_wi_id = f"wi-{int(datetime.now().timestamp())}"
    now = datetime.now().isoformat()

    cur.execute("""
        INSERT INTO dm_workitem
        (workitem_id, workflow_id, performer, activity_name, status, r_creation_date)
        VALUES (?, ?, ?, ?, ?, ?)
    """, (new_wi_id, wi["workflow_id"], performer, "Actividad Siguiente", "PENDIENTE", now))

    conn.commit()
    conn.close()

    return {
        "status": "advanced",
        "old_workitem": workitem_id,
        "new_workitem": new_wi_id
    }


print(">>> RUTAS FINALES:", [r.path for r in app.routes])
