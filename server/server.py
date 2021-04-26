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
	print("identitiy: " + user_identity)

	user = db.get_user_by_name(user_identity)
	print(request.json)
	if "quiz" in request.json and "title" in request.json:
		quiz = user.add_quiz(request.json["quiz"], request.json["title"])
		if quiz:
			return "created quizz successfully", 200
		else:
			return "json object is not correct", 400
	else:
		return "need quiz and title in json object", 400

@app.route("/get_quizzes/<username>", methods=["GET"])
def get_quizzes(username):
	quizzes_list = db.get_user_quizzes_by_name(username)
	quizzes = [quiz.toDict() for quiz in quizzes_list]
	for quiz in quizzes:
		print(quiz)
	print(quizzes)
	quizzes_dict = {"quizzes": quizzes}
	print(quizzes_dict)
	return quizzes_dict, 200

@app.route("/get_quiz/<quiz_id>", methods=["GET"])
def get_quiz(quiz_id):
	quiz = db.get_quiz_by_id(quiz_id)
	if quiz is not None:
		return quiz.toDict(), 200
	else:
		return f"no quiz with id {quiz_id}", 404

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

	if(not user): # checks that the username doesn't exist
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