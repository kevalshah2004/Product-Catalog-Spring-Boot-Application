from fastapi import FastAPI
import py_eureka_client.eureka_client as eureka_client
from recommender import model
from contextlib import asynccontextmanager

@asynccontextmanager
async def lifespan(app: FastAPI):
    # Register with Eureka
    await eureka_client.init_async(
        eureka_server="http://localhost:8761/eureka",
        app_name="ML-SERVICE",
        instance_port=8000
    )
    model.train() # Initial train on startup
    yield

app = FastAPI(lifespan=lifespan)

@app.get("/recommend/{product_id}")
async def recommend(product_id: int):
    ids = model.get_recommendations(product_id)
    return ids