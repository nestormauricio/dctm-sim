from fastapi import FastAPI, HTTPException
import sqlite3
import os

app = FastAPI(title="Documentum Simulado")

DB_PATH = "repo.db"

# -------------------------------------------------------
#  CREACIÓN DE BASE DE DATOS Y TABLAS
# -------------------------------------------------------
def inicializar_db():
    conn = sqlite3.connect(DB_PATH)
    cur = conn.cursor()

    # Habilitar retorno por nombre de columna
    conn.row_factory = sqlite3.Row

    # Tabla de documentos simulados
    cur.execute("""
        CREATE TABLE IF NOT EXISTS dm_document (
            r_object_id TEXT PRIMARY KEY,
            object_name TEXT NOT NULL,
            r_creator_name TEXT NOT NULL,
            r_creation_date TEXT
        )
    """)

    # Tabla de workflows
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

    # Tabla de workitems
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


# Inicializar base si no existe
if not os.path.exists(DB_PATH):
    inicializar_db()

# -------------------------------------------------------
#  ENDPOINT PRINCIPAL
# -------------------------------------------------------
@app.get("/")
def home():
    return {"mensaje": "API Documentum Simulada Activa"}


# -------------------------------------------------------
#  OBTENER DOCUMENTO POR ID
# -------------------------------------------------------
@app.get("/document/{object_id}")
def get_document(object_id: str):
    conn = sqlite3.connect(DB_PATH)
    conn.row_factory = sqlite3.Row
    cur = conn.cursor()

    result = cur.execute(
        "SELECT * FROM dm_document WHERE r_object_id = ?",
        (object_id,)
    ).fetchone()

    conn.close()

    if not result:
        raise HTTPException(status_code=404, detail="Documento no encontrado")

    return dict(result)


# -------------------------------------------------------
#  CREAR DOCUMENTO
# -------------------------------------------------------
@app.post("/document/create")
def create_document(name: str, creator: str = "admin"):
    conn = sqlite3.connect(DB_PATH)
    conn.row_factory = sqlite3.Row
    cur = conn.cursor()

    new_id = f"obj-{1000 + cur.execute('SELECT COUNT(*) FROM dm_document').fetchone()[0]}"

    cur.execute("""
        INSERT INTO dm_document (r_object_id, object_name, r_creator_name, r_creation_date)
        VALUES (?, ?, ?, datetime('now'))
    """, (new_id, name, creator))

    conn.commit()
    conn.close()

    return {
        "mensaje": "Documento creado",
        "object_id": new_id
    }


# -------------------------------------------------------
#  WORKFLOW - CREAR NUEVO WORKFLOW
# -------------------------------------------------------
@app.post("/workflow/start")
def start_workflow(
    object_name: str,
    target_document: str,
    creator: str = "system"
):
    conn = sqlite3.connect(DB_PATH)
    conn.row_factory = sqlite3.Row
    cur = conn.cursor()

    new_id = f"wf-{1000 + cur.execute('SELECT COUNT(*) FROM dm_workflow').fetchone()[0]}"

    cur.execute("""
        INSERT INTO dm_workflow
        (workflow_id, object_name, r_creator_name, r_creation_date, current_state, target_document)
        VALUES (?, ?, ?, datetime('now'), 'START', ?)
    """, (new_id, object_name, creator, target_document))

    workitem_id = f"wi-{1000 + cur.execute('SELECT COUNT(*) FROM dm_workitem').fetchone()[0]}"

    cur.execute("""
        INSERT INTO dm_workitem
        (workitem_id, workflow_id, performer, activity_name, status, r_creation_date)
        VALUES (?, ?, ?, 'Revisión Inicial', 'PENDING', datetime('now'))
    """, (workitem_id, new_id, creator))

    conn.commit()
    conn.close()

    return {
        "mensaje": "Workflow creado",
        "workflow_id": new_id,
        "primer_workitem": workitem_id
    }


# -------------------------------------------------------
#  WORKFLOW - VER DETALLES
# -------------------------------------------------------
@app.get("/workflow/{workflow_id}")
def get_workflow(workflow_id: str):
    conn = sqlite3.connect(DB_PATH)
    conn.row_factory = sqlite3.Row
    cur = conn.cursor()

    wf = cur.execute(
        "SELECT * FROM dm_workflow WHERE workflow_id = ?",
        (workflow_id,)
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
#  WORKFLOW - AVANZAR ACTIVIDAD
# -------------------------------------------------------
@app.post("/workflow/advance/{workitem_id}")
def advance_workflow(workitem_id: str, next_user: str = "system"):
    conn = sqlite3.connect(DB_PATH)
    conn.row_factory = sqlite3.Row
    cur = conn.cursor()

    item = cur.execute(
        "SELECT * FROM dm_workitem WHERE workitem_id = ?",
        (workitem_id,)
    ).fetchone()

    if not item:
        conn.close()
        raise HTTPException(status_code=404, detail="Workitem no encontrado")

    if item["status"] != "PENDING":
        conn.close()
        raise HTTPException(status_code=400, detail="Workitem ya completado")

    workflow_id = item["workflow_id"]

    cur.execute(
        "UPDATE dm_workitem SET status = 'COMPLETED' WHERE workitem_id = ?",
        (workitem_id,)
    )

    next_workitem_id = f"wi-{1000 + cur.execute('SELECT COUNT(*) FROM dm_workitem').fetchone()[0]}"

    cur.execute("""
        INSERT INTO dm_workitem
        (workitem_id, workflow_id, performer, activity_name, status, r_creation_date)
        VALUES (?, ?, ?, 'Aprobación Final', 'PENDING', datetime('now'))
    """, (next_workitem_id, workflow_id, next_user))

    cur.execute(
        "UPDATE dm_workflow SET current_state = 'IN_PROGRESS' WHERE workflow_id = ?",
        (workflow_id,)
    )

    conn.commit()
    conn.close()

    return {
        "mensaje": "Actividad avanzada",
        "nuevo_workitem": next_workitem_id
    }






















# from fastapi import FastAPI, HTTPException, Query
# import sqlite3
# from dql_engine import ejecutar_dql

# app = FastAPI(title="Simulador Documentum API", version="1.0")

# DB_PATH = "repo.db"


# # -------------------------------------------------------
# #  UTILIDAD: CONEXIÓN
# # -------------------------------------------------------
# def get_conn():
#     conn = sqlite3.connect(DB_PATH)
#     conn.row_factory = sqlite3.Row
#     return conn


# # -------------------------------------------------------
# #  ENDPOINT BASE
# # -------------------------------------------------------
# @app.get("/")
# def raiz():
#     return {
#         "mensaje": "Simulador de Documentum activo",
#         "endpoints": [
#             "/document/{id}",
#             "/dql?q=...",
#             "/documentos",
#             "/crear"
#         ]
#     }


# # -------------------------------------------------------
# #  OBTENER DOCUMENTO POR ID
# # -------------------------------------------------------
# @app.get("/document/{object_id}")
# def obtener_documento(object_id: str):
#     conn = get_conn()
#     cur = conn.cursor()

#     row = cur.execute(
#         "SELECT * FROM dm_document WHERE r_object_id = ?",
#         (object_id,)
#     ).fetchone()

#     conn.close()

#     if not row:
#         raise HTTPException(status_code=404, detail="Documento no encontrado")

#     return dict(row)


# # -------------------------------------------------------
# #  LISTAR TODOS LOS DOCUMENTOS
# # -------------------------------------------------------
# @app.get("/documentos")
# def listar_documentos():
#     conn = get_conn()
#     cur = conn.cursor()

#     rows = cur.execute("SELECT * FROM dm_document").fetchall()
#     conn.close()

#     return [dict(r) for r in rows]


# # -------------------------------------------------------
# #  CREAR DOCUMENTO (SIMULADO)
# # -------------------------------------------------------
# @app.post("/crear")
# def crear_documento(
#     object_name: str,
#     owner_name: str = "system",
#     tipo: str = "dm_document"
# ):
#     conn = get_conn()
#     cur = conn.cursor()

#     # generar ID tipo Documentum
#     nuevo_id = f"obj-{1000 + cur.execute('SELECT COUNT(*) FROM dm_document').fetchone()[0]}"

#     cur.execute("""
#         INSERT INTO dm_document
#         (r_object_id, object_name, owner_name, r_creation_date, a_content_type)
#         VALUES (?, ?, ?, datetime('now'), ?)
#     """, (nuevo_id, object_name, owner_name, "pdf"))

#     conn.commit()
#     conn.close()

#     return {
#         "mensaje": "Documento creado",
#         "id": nuevo_id,
#         "object_name": object_name
#     }


# # -------------------------------------------------------
# #  MOTOR DQL
# # -------------------------------------------------------
# @app.get("/dql")
# def ejecutar_dql_api(q: str = Query(..., description="Consulta DQL")):
#     """
#     Endpoint que ejecuta DQL simulado (como Documentum).
#     Ejemplo:
#       /dql?q=select * from dm_document
#     """
#     resultado = ejecutar_dql(q)
#     return resultado



















# from fastapi import FastAPI, HTTPException
# import sqlite3

# app = FastAPI(title="Documentum Simulado")

# def db():
#     return sqlite3.connect("repo.db")

# @app.get("/")
# def root():
#     return {"status": "Documentum Simulado OK"}

# @app.get("/document/{object_id}")
# def get_document(object_id: str):
#     con = db()
#     cur = con.cursor()
#     cur.execute("SELECT * FROM dm_document WHERE r_object_id = ?", (object_id,))
#     row = cur.fetchone()
#     con.close()

#     if not row:
#         raise HTTPException(status_code=404, detail="Documento no encontrado")

#     return {
#         "r_object_id": row[0],
#         "object_name": row[1],
#         "owner_name": row[2],
#         "r_creation_date": row[3],
#         "r_modify_date": row[4],
#         "r_version_label": row[5],
#         "content_path": row[6]
#     }