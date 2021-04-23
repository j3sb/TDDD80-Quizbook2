from flask import jsonify
from flask import request

from flask_jwt_extended import jwt_required, create_access_token, get_jwt_identity, get_jwt

from app import app, debug_flag
import db_functions as db


def init_db():
	db.reset_data_base()


@app.route("/") # in tests
def a():
	return "hello", 200

@app.route("/create_quiz", methods=["POST"])
@jwt_required()
def create_quiz():
	user_identity = get_jwt_identity()
	print(user_identity)
	
	return 200

@app.route("/get_quizzes/<username>", methods=["GET"])
def get_quizzes(username):
	
	return 200

@app.route("/quiz/<quiz_id>", methods=["GET"])
def get_quiz(quiz_id):
	return  200

@app.route("/post_comment", methods=["POST"])
@jwt_required()
def post_comment():

	comment = request.form["comment"]
	return  200

@app.route("/dislike/<quiz_id>", methods=["POST"])
@jwt_required()
def dislike():
		return  200
		
@app.route("/like/<quiz_id>", methods=["POST"])
@jwt_required()
def like():
		return  200


@app.route("/create_user", methods=["POST"])
def add_user():
	user = db.new_user(request.form["username"], request.form["password"])

	if(not user):
		return "user already exists", 409

	#db.new_user(request.form["username"], request.form["password"])
	
	return {"id": user.id}, 200
	
@app.route("/get_user/<username>", methods=["POST"])
def get_user():
	return  200

@app.route("/get_friends", methods=["POST"])
@jwt_required()
def get_friends():
	return  200

@app.route("/get_follows", methods=["POST"])
@jwt_required()
def get_follows():
	return  200

@app.route("/user/login", methods=["POST"])
def login_user():
	username =	request.form["username"]
	if(db.login(username, request.form["password"])):
		access_token = create_access_token(identity = username)
		db.add_token(access_token, app.config['JWT_IDENTITY_CLAIM'])

		return {"token": access_token}, 200
	else:
		return "login failed", 403

@app.route("/user/logout", methods=["POST"])
@jwt_required()
def logout_user():
	user_identity = get_jwt_identity()
	token_id = get_jwt()['jti']

	db.revoke_token(token_id, user_identity)

	return "logout successful", 200


@app.route("/reset", methods=["GET"])
def rst():
	db.reset_data_base()
	return "https://www.youtube.com/watch?v=dQw4w9WgXcQ", 200


if __name__ == "__main__":
	app.debug = debug_flag
	app.run()