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
	rv = client.post("/create_user/algot_360/123togla123")
	assert rv.status_code == 200
	uID = str(rv.get_json()["id"])
	
	rv = client.post("/create_user/algot_360/123togla123")
	assert rv.status_code == 409


	rv = client.post("/user/login/algot_360/123togla123")
	assert rv.status_code == 200
	authToken = str(rv.get_json()["token"])

	print(authToken)

	rv = client.get("/get_self",
		headers = {
			"Authorization": f"Bearer {authToken}" #https://www.youtube.com/watch?v=dQw4w9WgXcQ
		}
	)
	assert rv.status_code == 200

	rv = client.post("/add_friend/1",
		headers = {
			"Authorization": f"Bearer {authToken}"
		}
	)
	assert rv.status_code == 200

	rv = client.post("/add_follow/1",
		headers = {
			"Authorization": f"Bearer {authToken}"
		}
	)
	assert rv.status_code == 200

	rv = client.get("/get_friends",
		headers = {
			"Authorization": f"Bearer {authToken}"
		}
	)
	assert rv.status_code == 200

	rv = client.get("/get_follows",
		headers = {
			"Authorization": f"Bearer {authToken}"
		}
	)
	assert rv.status_code == 200
	
	rv = client.post("/user/logout",
		headers = {
			"Authorization": f"Bearer {authToken}" 
		})
	assert rv.status_code == 200


def test_errors(client):
	rv = client.put("/messagessssssssss")
	assert rv.status_code == 404

	rv = client.post("/user/login/123jagfinnsinte/intejagheller")
	assert rv.status_code == 403

	rv = client.post("/user/logout")
	assert rv.status_code == 401

def test_reset(client):
	rv = client.get("/reset")
	assert rv.status_code == 200