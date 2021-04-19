import tempfile
import os
import pytest
import server

#pytest --cov-report term-missing --cov=server test_server.py

@pytest.fixture
def client():
    db_fd, name = tempfile.mkstemp()
    server.app.config["SQLALCHEMY_DATABASE_URI"] = "sqlite:///" + str(name)
    server.app.config["TESTING"] = True
    with server.app.test_client() as client:
        with server.app.app_context():
            server.init_db()
        yield client
    os.close(db_fd)
    os.unlink(name)


def	test_start(client):
    rv = client.get("/")
    assert b"hello" in rv.data


def test_add_user(client):
    rv = client.post("/user", data = {
            "username": "algot_360",
            "password": "123togla123"
        }
    )
    assert rv.status_code == 200
    uID = str(rv.get_json()["id"])
    
    rv = client.post("/user", data = {
            "username": "algot_360",
            "password": "123togla123"
        }
    )
    assert rv.status_code == 409


    rv = client.post("/user/login", data = {
            "username": "algot_360",
            "password": "123togla123"
        }
    )
    assert rv.status_code == 200
    authToken = str(rv.get_json()["token"])

    print(authToken)


    rv = client.post("/messages",
        data = {
            "message": "henlo"
        },
        headers = {
            "Authorization": f"Bearer {authToken}" #https://www.youtube.com/watch?v=dQw4w9WgXcQ
        }
    )
    assert rv.status_code == 200
    mID = str(rv.get_json()["id"])
    
    rv = client.get("/messages")
    assert rv.status_code == 200

    rv = client.get("/messages/" + mID)
    assert rv.status_code == 200
    
    rv = client.delete("/messages/" + mID,
        headers = {
            "Authorization": f"Bearer {authToken}"
        })
    assert rv.status_code == 200

    rv = client.post("/messages",
        data = {
            "message": "henlo 2.0"
        },
        headers = {
            "Authorization": f"Bearer {authToken}"
        }
    )
    assert rv.status_code == 200

    mID = str(rv.get_json()["id"])

    rv = client.get("/messages/unread/" + uID,
        headers = {
            "Authorization": f"Bearer {authToken}"
        })
    assert rv.status_code == 200

    rv = client.post("/messages/" + mID + "/read/" + uID,
        headers = {
            "Authorization": f"Bearer {authToken}" 
        })
    assert rv.status_code == 200

    rv = client.post("/user/logout",
        headers = {
            "Authorization": f"Bearer {authToken}" 
        })
    assert rv.status_code == 200


def test_errors(client):
    rv = client.put("/messages")
    assert rv.status_code == 405
    rv = client.put("/messagessssssssss")
    assert rv.status_code == 404
    rv = client.post("/messages/99999999999/read/99999999999")
    assert rv.status_code == 401
    rv = client.delete("/messages/99999999999")
    assert rv.status_code == 401
    rv = client.post("/messages", data = {
        "message": "ksjdhflkasjdhflkasjhdflkajshdflkasjhdfaskljdhfalskjdhflaksjklasjdfölkhjaslödkfjöalskdjfölkasjdfölkajsdfölkjasdöflkjasdölkfjasdölkjfasöldkjfasöldkjfasölkdjfaösldkjfaölskdfjaösldkjfaslödkjfölaskdjfölaskdjfdhfaslkdjhfasldkjfhasldkjfhaslkdjhfaslkjhdflaksdjhf"
    })
    assert rv.status_code == 401

    rv = client.post("/user/login", data = {
            "username": "123jagfinnsinte",
            "password": "intejagheller"
        }
    )
    assert rv.status_code == 403

    rv = client.post("/user/logout")
    assert rv.status_code == 401

def test_reset(client):
    rv = client.get("/reset")
    assert rv.status_code == 200