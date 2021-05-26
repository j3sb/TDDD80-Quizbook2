from flask import jsonify
from flask import request

from flask_jwt_extended import jwt_required, create_access_token, get_jwt_identity, get_jwt

from app import app, debug_flag
import db_functions as db

# reset the whole databse
def init_db():
	db.reset_data_base()

# simple test to see if the server is responding
@app.route("/")
def a():
	return "hello", 200

# json test
@app.route("/test")
def b():
	return {"test": "hello world"}, 200

# adds a quiz to the database
@app.route("/create_quiz", methods=["POST"])
@jwt_required()
def create_quiz():
	# get user
	user_identity = get_jwt_identity()
	user = db.get_user_by_name(user_identity)

	print(request.json)
	
	if "questions" in request.json and "title" in request.json:
		# add the quiz to the database
		quiz = db.add_quiz(user, request.json["questions"], request.json["title"])
		#checks if it was successful
		if quiz:
			return "created quizz successfully", 200
		else:
			return "json object is not correct", 400
	else:
		return "need quiz and title in json object", 400

# returns a list of quizzes from the selected user
@app.route("/get_quizzes/<user_id>", methods=["GET"])
def get_quizzes(user_id):
	# get list of quiz
	quizzes_list = db.get_user_quizzes_by_id(user_id)
	# convert to a list of dict
	quizzes = [quiz.toDict() for quiz in quizzes_list]
	# convert to a dict
	quizzes_dict = {"quizzes": quizzes}
	return quizzes_dict, 200

# get a specific quiz
@app.route("/get_quiz/<quiz_id>", methods=["GET"])
def get_quiz(quiz_id):
	# get quiz
	quiz = db.get_quiz_by_id(quiz_id)
	# check if it exists
	if quiz is not None:
		return quiz.toDict(), 200
	else:
		return f"no quiz with id {quiz_id}", 404

# adds a comment to a quiz
@app.route("/post_comment/<quiz_id>/<comment>", methods=["POST"])
@jwt_required()
def post_comment(quiz_id, comment):
	# get user
	user_identity = get_jwt_identity()
	user = db.get_user_by_name(user_identity)

	# get quiz
	quiz = db.get_quiz_by_id(quiz_id)

	# add comment to quiz
	comment = db.add_comment(user, comment, quiz)

	# check if it was successful
	if comment is not None:
		return "created comment successfully", 200
	else:
		return "failed to create comment", 400

# dislike a quiz
@app.route("/dislike/<quiz_id>", methods=["POST"])
@jwt_required()
def dislike(quiz_id):
	# get user
	user_identity = get_jwt_identity()
	user = db.get_user_by_name(user_identity)

	# get quiz
	quiz = db.get_quiz_by_id(quiz_id)

	# dislike quiz
	db.dislike_quiz(user, quiz)

	return "disliked quiz successfully", 200
		
@app.route("/like/<quiz_id>", methods=["POST"])
@jwt_required()
def like(quiz_id):
	# get user
	user_identity = get_jwt_identity()
	user = db.get_user_by_name(user_identity)

	# get quiz
	quiz = db.get_quiz_by_id(quiz_id)

	# like quiz
	db.like_quiz(user, quiz)

	return "liked quiz successfully", 200

# creates a new user and returns it's id
@app.route("/create_user/<username>/<password>", methods=["POST"])
def add_user(username, password):
	# create and adds the user to the database
	user = db.new_user(username, password)

	# checks that the username doesn't exist
	if(not user): 
		return "user already exists", 409
	
	return {"id": user.id}, 200

# get yourself by using the jwt token
@app.route("/get_self", methods=["GET"])
@jwt_required()
def get_self():
	# get user
	user_identity = get_jwt_identity()
	user = db.get_user_by_name(user_identity)

	# check that the user exists
	# this should never failed because the user has a valid jwt token if it came here
	if user is not None:
		print(user.toDict())
		return user.toDict(), 200
	else:
		return f"you don't exist", 404

# get a specific user
@app.route("/get_user/<user_id>", methods=["GET"])
def get_user(user_id):
	# get user
	user = db.get_user_by_id(user_id)
	
	# check that the user exists
	if user is not None:
		print(user.toDict())
		return user.toDict(), 200
	else:
		return f"no user with id {user_id}", 404

# get list of friends
@app.route("/get_friends", methods=["GET"])
@jwt_required()
def get_friends():
	# get user
	user_identity = get_jwt_identity()
	user = db.get_user_by_name(user_identity)

	# get list of friends
	friends_list = db.get_user_friends_by_name(user.username)

	# convert to a list of dicts
	friends = [user.toDict() for user in friends_list]

	# convert to a dict
	friends_dict = {"friends": friends}
	return friends_dict, 200

# get list of follows
@app.route("/get_follows", methods=["GET"])
@jwt_required()
def get_follows():
	# get user
	user_identity = get_jwt_identity()
	user = db.get_user_by_name(user_identity)

	# get list of follows
	follows_list = db.get_user_follows_by_name(user.username)

	# convert to list of dicts
	follows = [user.toDict() for user in follows_list]

	# convert to dict
	follows_dict = {"follows": follows}
	return follows_dict, 200


@app.route("/add_follow/<user_id>", methods=["POST"])
@jwt_required()
def add_follow(user_id):
	# get the "author"
	user_identity = get_jwt_identity()
	user = db.get_user_by_name(user_identity)

	# get the user that is getting followed
	to_follow = db.get_user_by_id(user_id)

	# check that it exists
	if to_follow is not None:
		# add to the follows in the database
		db.add_follow(user, to_follow)
		return "added follow successfully", 200
	else:
		return f"user with user id {user_id} doesn't exist", 404


@app.route("/add_friend/<user_id>", methods=["POST"])
@jwt_required()
def add_friend(user_id):
	# get the "author"
	user_identity = get_jwt_identity()
	user = db.get_user_by_name(user_identity)

	# get the friend
	to_friend = db.get_user_by_id(user_id)
	
	# check that the friend exists
	if to_friend is not None:
		# check if the author has a pending request from the friend
		if to_friend in user.friend_requests:
			# set them both as friends and remove the friend request
			db.add_friend(user, to_friend)
			db.remove_friend_request(user, to_friend)
			return "added friend", 200
		else:
			# else send a friend request
			db.add_friend_request(to_friend, user)
			return "added friend request", 200
			
	else:
		return f"user with user id {user_id} doesn't exist", 404

# removes a user from the authors follows
@app.route("/remove_follow/<user_id>", methods=["POST"])
@jwt_required()
def remove_follow(user_id):
	# get the author
	user_identity = get_jwt_identity()
	user = db.get_user_by_name(user_identity)

	# get the user that is getting unfollowed
	to_not_follow = db.get_user_by_id(user_id)

	# remove it and check if it was successful
	if db.remove_follow(user, to_not_follow):
		return "removed follow successfully", 200
	else:
		return "failed to remove follow", 404

# remove friend from friend list
@app.route("/remove_friend/<user_id>", methods=["POST"])
@jwt_required()
def remove_friend(user_id):
	# get the author
	user_identity = get_jwt_identity()
	user = db.get_user_by_name(user_identity)
	
	# get the friend that is getting unfriended
	to_not_friend = db.get_user_by_id(user_id)
	
	# remove the friend from both users and check if it was successful
	if db.remove_friend(user, to_not_friend):
		return "removed friend successfully", 200
	else:
		return "failed to remove friend", 404

# login to get sessions token
@app.route("/user/login/<username>/<password>", methods=["POST"])
def login_user(username, password):
	# check login credentials
	if(db.login(username, password)):
		# create new access token and add it to the database
		access_token = create_access_token(identity = username)
		db.add_token(access_token, app.config['JWT_IDENTITY_CLAIM'])
		
		# send the token to the user
		return {"token": access_token, "id": db.get_user_by_name(username).id}, 200
	else:
		return "login failed", 403

# logs the user out and revokes the token
@app.route("/user/logout", methods=["POST"])
@jwt_required()
def logout_user():
	# get the user
	user_identity = get_jwt_identity()
	token_id = get_jwt()['jti']

	# revoke the token
	db.revoke_token(token_id, user_identity)

	return "logout successful", 200

# search for users from their usernames
@app.route("/search/<username>", methods=["GET"])
def search(username):
	# get potential users
	users = db.search_username(username)
	# convert to list of dict
	user_list = [user.toDict() for user in users]
	# convert to dict
	user_dict = {"users": user_list}
	return user_dict, 200

@app.route("/reset", methods=["GET"])
def rst():
	# reset the database
	db.reset_data_base()
	# get them good (:
	return "https://www.youtube.com/watch?v=dQw4w9WgXcQ", 200


app.debug = debug_flag
if __name__ == "__main__":
	app.debug = debug_flag
	app.run()