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

@app.route("/test")
def b():
	return {"test": "hello world"}, 200


@app.route("/create_quiz", methods=["POST"])
@jwt_required()
def create_quiz():
	user_identity = get_jwt_identity()
	user = db.get_user_by_name(user_identity)

	print(request.json)
	
	if "questions" in request.json and "title" in request.json:
		quiz = db.add_quiz(user, request.json["questions"], request.json["title"])
		if quiz:
			return "created quizz successfully", 200
		else:
			print("a")
			return "json object is not correct", 400
	else:
		print("b")
		return "need quiz and title in json object", 400

@app.route("/get_quizzes/<user_id>", methods=["GET"])
def get_quizzes(user_id):
	quizzes_list = db.get_user_quizzes_by_id(user_id)
	quizzes = [quiz.toDict() for quiz in quizzes_list]
	quizzes_dict = {"quizzes": quizzes}
	return quizzes_dict, 200

@app.route("/get_quiz/<quiz_id>", methods=["GET"])
def get_quiz(quiz_id):
	quiz = db.get_quiz_by_id(quiz_id)
	if quiz is not None:
		return quiz.toDict(), 200
	else:
		return f"no quiz with id {quiz_id}", 404

@app.route("/post_comment/<quiz_id>/<comment>", methods=["POST"])
@jwt_required()
def post_comment(quiz_id, comment):
	user_identity = get_jwt_identity()
	user = db.get_user_by_name(user_identity)

	quiz = db.get_quiz_by_id(quiz_id)

	comment = db.add_comment(user, comment, quiz)

	if comment is not None:
		return "created comment successfully", 200
	else:
		return "failed to create comment", 400


@app.route("/dislike/<quiz_id>", methods=["POST"])
@jwt_required()
def dislike(quiz_id):
	user_identity = get_jwt_identity()
	user = db.get_user_by_name(user_identity)

	quiz = db.get_quiz_by_id(quiz_id)

	db.dislike_quiz(user, quiz)

	return "disliked quiz successfully", 200
		
@app.route("/like/<quiz_id>", methods=["POST"])
@jwt_required()
def like(quiz_id):
	user_identity = get_jwt_identity()
	user = db.get_user_by_name(user_identity)

	quiz = db.get_quiz_by_id(quiz_id)

	db.like_quiz(user, quiz)
	return "liked quiz successfully", 200


@app.route("/create_user/<username>/<password>", methods=["POST"])
def add_user(username, password):
	user = db.new_user(username, password)

	if(not user): # checks that the username doesn't exist
		return "user already exists", 409

	#db.new_user(request.form["username"], request.form["password"])
	
	return {"id": user.id}, 200


@app.route("/get_self", methods=["GET"])
@jwt_required()
def get_self():
	user_identity = get_jwt_identity()
	user = db.get_user_by_name(user_identity)
	if user is not None:
		print(user.toDict())
		return user.toDict(), 200
	else:
		return f"you don't exist", 404

@app.route("/get_user/<user_id>", methods=["GET"])
def get_user(user_id):
	user = db.get_user_by_id(user_id)
	if user is not None:
		print(user.toDict())
		return user.toDict(), 200
	else:
		return f"no user with id {user_id}", 404

@app.route("/get_friends", methods=["GET"])
@jwt_required()
def get_friends():
	user_identity = get_jwt_identity()
	user = db.get_user_by_name(user_identity)
	friends_list = db.get_user_friends_by_name(user.username)
	friends = [user.toDict() for user in friends_list]
	friends_dict = {"friends": friends}
	return friends_dict, 200

@app.route("/get_follows", methods=["GET"])
@jwt_required()
def get_follows():
	user_identity = get_jwt_identity()
	user = db.get_user_by_name(user_identity)
	follows_list = db.get_user_follows_by_name(user.username)
	follows = [user.toDict() for user in follows_list]
	follows_dict = {"follows": follows}
	return follows_dict, 200


@app.route("/add_follow/<user_id>", methods=["POST"])
@jwt_required()
def add_follow(user_id):
	user_identity = get_jwt_identity()
	user = db.get_user_by_name(user_identity)

	to_follow = db.get_user_by_id(user_id)
	if to_follow is not None:
		db.add_follow(user, to_follow)
		return "added follow successfully", 200
	else:
		return f"user with user id {user_id} doesn't exist", 404


@app.route("/add_friend/<user_id>", methods=["POST"])
@jwt_required()
def add_friend(user_id):
	user_identity = get_jwt_identity()
	user = db.get_user_by_name(user_identity)

	to_friend = db.get_user_by_id(user_id)
	if to_friend is not None:
		if to_friend in user.friend_requests:
			db.add_friend(user, to_friend)
			db.remove_friend_request(user, to_friend)
			return "added friend", 200
		else:
			db.add_friend_request(to_friend, user)
			return "added friend request", 200
			
	else:
		return f"user with user id {user_id} doesn't exist", 404

@app.route("/remove_follow/<user_id>", methods=["POST"])
@jwt_required()
def remove_follow(user_id):
	user_identity = get_jwt_identity()
	user = db.get_user_by_name(user_identity)

	to_not_follow = db.get_user_by_id(user_id)

	if db.remove_follow(user, to_not_follow):
		return "removed follow successfully", 200
	else:
		return "failed to remove follow", 404
	
@app.route("/remove_friend/<user_id>", methods=["POST"])
@jwt_required()
def remove_friend(user_id):
	user_identity = get_jwt_identity()
	user = db.get_user_by_name(user_identity)
	
	to_not_friend = db.get_user_by_id(user_id)
	
	if db.remove_friend(user, to_not_friend):
		return "removed friend successfully", 200
	else:
		return "failed to remove friend", 404

@app.route("/user/login/<username>/<password>", methods=["POST"])
def login_user(username, password):
	if(db.login(username, password)):
		access_token = create_access_token(identity = username)
		db.add_token(access_token, app.config['JWT_IDENTITY_CLAIM'])

		return {"token": access_token, "id": db.get_user_by_name(username).id}, 200
	else:
		return "login failed", 403

@app.route("/user/logout", methods=["POST"])
@jwt_required()
def logout_user():
	user_identity = get_jwt_identity()
	token_id = get_jwt()['jti']

	db.revoke_token(token_id, user_identity)

	return "logout successful", 200

@app.route("/search/<username>", methods=["GET"])
def search(username):
	users = db.search_username(username)
	user_list = [user.toDict() for user in users]
	user_dict = {"users": user_list}
	return user_dict, 200

@app.route("/reset", methods=["GET"])
def rst():
	db.reset_data_base()
	return "https://www.youtube.com/watch?v=dQw4w9WgXcQ", 200


app.debug = debug_flag
if __name__ == "__main__":
	app.debug = debug_flag
	app.run()