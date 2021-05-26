from db import *
import random
import hashlib
from flask_jwt_extended import decode_token
from datetime import datetime, timezone

# ----- Comment FUNCTIONS -----

# Primary functions
def query_comments():
	return Comment.query

def get_comment(cID):
	comment.author.append()
	return Comment.query.filter(Comment.id == cID).first()

def add_comment(author, new_comment, quiz):
	#Creates a new comment to the database
	comment = Comment(author = author, comment = new_comment, timestamp = datetime.now().timestamp())
	quiz.comments.append(comment)
	db.session.add(comment)
	db.session.commit()
	return comment

# ----- QUIZ FUNCTIONS -----
def get_quiz_by_id(qID):
	return Quiz.query.filter(Quiz.id == qID).first()

def get_quiz_question(qID):
	quiz = get_quiz_by_id(qID)
	return quiz.question

def get_quiz_comment(qID):
	quiz = get_quiz_by_id(qID)
	return quiz.comment

def get_quiz_likes(qID):
	quiz = get_quiz_by_id(qID)
	return quiz.likes

def get_quiz_timestamp(qID):
	quiz = get_quiz_by_id(qID)
	return quiz.timestamp

def add_quiz(author, questions, title):
	#Creates a new quiz and saves it in the database
	quiz = Quiz(author = author, timestamp = datetime.now().timestamp(), likes = 0, title = title)
	for question in questions:
		print(question)
		if "questionType" in question:
			type_int = question["questionType"]
		else:
			print("type is not correct")
			return False

		if "question" in question:
			quest = Question(question = question["question"], questionType = type_int)
		else:
			print("question is not correct")
			return False

		if "answers" in question:
			for ans in question["answers"]:
				if "isTrue" in ans and "answer" in ans:
					quest.answers.append(
						Answer(answer = ans["answer"], isTrue = ans["isTrue"])
					)
				else:
					print("answerrrrr is not correct")
					return False
		else:
			print("answerssssss is not correct")
			return False
		quiz.questions.append(quest)

	author.quizzes.append(quiz)
	db.session.add(quiz)
	db.session.commit()
	return quiz

def dislike_quiz(user, quiz):
	# Changes the likes on a quiz based on if the user already liked it
	for liked_quiz in user.likes:
		if liked_quiz.quiz.id == quiz.id:
			if liked_quiz.value is None:
				liked_quiz.value = False
				quiz.likes -= 1
				db.session.commit()
				return

			elif liked_quiz.value == True:
				liked_quiz.value = False
				quiz.likes -= 2
				db.session.commit()
				return

			elif liked_quiz.value == False:
				liked_quiz.value = None
				quiz.likes += 1
				db.session.commit()
				return

	new_liked_quiz = LikedQuiz(quiz = quiz, value = False)
	user.likes.append(new_liked_quiz)
	quiz.likes -= 1
	db.session.commit()
		
def like_quiz(user, quiz):
	# Changes the likes on a quiz based on if the user already liked it
	for liked_quiz in user.likes:
		if liked_quiz.quiz.id == quiz.id:
			if liked_quiz.value is None:
				liked_quiz.value = True
				quiz.likes += 1
				db.session.commit()
				return

			elif liked_quiz.value == False:
				liked_quiz.value = True
				quiz.likes += 2
				db.session.commit()
				return

			elif liked_quiz.value == True:
				liked_quiz.value = None
				quiz.likes -= 1
				db.session.commit()
				return
	
	new_liked_quiz = LikedQuiz(quiz = quiz, value = True)
	user.likes.append(new_liked_quiz)
	quiz.likes += 1
	db.session.commit()


# ----- QUESTION FUNCTIONS ----- from one Quiz
def get_question_by_id(qID):
	return Question.query.filter(Question.id == qID).first()

def get_question(qID):
	question = get_question_by_id(qID)
	return question.question

def get_question_type(qID):
	question = get_question_by_id(qID)
	return question.question_type

def get_question_answer(qID):
	question = get_question_by_id(qID)
	return question.answer

#answer from question functions
def get_answer_by_id(aID):
	return Answer.query.filter(Answer.id == aID).first()

def get_answer(aID):
	answer = get_answer_by_id(aID)
	return answer.answer

def get_answer_isTrue(aID):
	answer = get_answer_by_id(aID)
	return answer.isTrue
	

	
# ----- USER FUNCTIONS -----

# Primary functions

def get_user_by_name(name):
	return User.query.filter(User.username == name).first()

def get_user_by_id(uID):
	return User.query.filter(User.id == uID).first()

def add_user(name, hash, hashSalt):
	#creates new user and adds it to the database
	user = User(username = name, password = hash, salt = hashSalt)
	db.session.add(user)
	db.session.commit()
	return user
	
def add_follow(user, to_follow):
	if to_follow not in user.follows:
		user.follows.append(to_follow)
		db.session.commit()

def add_friend(user, to_friend):
	#puts the chosen user in your friendlist
	if to_friend not in user.friends:
		user.friends.append(to_friend)
		to_friend.friends.append(user)
		db.session.commit()

def remove_friend_request(user, to_not_friend_request):
	#removes pending friendrequest
	user.friend_requests.remove(to_not_friend_request)
	db.session.commit()

def remove_follow(user, to_not_follow):
	#removes a user from your followlist
	if to_not_follow in user.follows:
		user.follows.remove(to_not_follow)
		db.session.commit()
		return True
	else:
		return False

def remove_friend(user, to_not_friend):
	#removes a user from your friendlist
	if to_not_friend in user.friends:
		user.friends.remove(to_not_friend)
		if user in to_not_friend.friends:
			to_not_friend.friends.remove(user)
		db.session.commit()
		return True
	else:
		return False

def add_friend_request(requested, requester):
	#Sends a friendrequest to another user
	if requested not in requester.friends:
		requested.friend_requests.append(requester)
		db.session.commit()	

def get_user_friends(uID):
	user = get_user_by_id(uID)
	return user.friends

def get_user_follows(uID):
	user = get_user_by_id(uID)
	return user.follows

def get_user_liked(uID):
	user = get_user_by_id(uID)
	return user.liked

def get_user_quizzes_by_id(uID):
	user = get_user_by_id(uID)
	return user.quizzes

def get_user_quizzes_by_name(name):
	user = get_user_by_name(name)
	return user.quizzes

def get_user_friends_by_name(name):
	user = get_user_by_name(name)
	return user.friends

def get_user_follows_by_name(name):
	user = get_user_by_name(name)
	return user.follows

def search_username(username):
	return User.query.filter(User.username.like("%" + username + "%")).all()
	

# Secondary functions

def salt_generator():
	'''Generates Salt'''
	salt = ''
	chars = 'abcdefghijklmnopqrstuvwxyzåäö123456789ABCDEFGHIJKLMNOPQRSTUVWXYZÅÄÖ1234567890~`!@#$%^&*()_-+={[}]|:;<,>.?/'
	for i in range(100):
		salt += random.choice(chars)
	return salt

def hash_password(password, salt = salt_generator()):
		salted_password = password + salt
		salted_password = salted_password.encode()
		hashpass = hashlib.sha256(salted_password)
		return hashpass, salt


def user_exist(username):
	return get_user_by_name(username) is not None # not sure


def new_user(username, password):
	#creates a new user if the user does not already exist
	if user_exist(username):
		return False
	else:
		hashpass, salt = hash_password(password)
		user = add_user(username, hashpass.digest(), salt)
		return user


def login(username, password):
	#login the user
	user = get_user_by_name(username)
	if user:
		hashed, a = hash_password(password, user.salt)
		return check_login(user, hashed) #.hexdigest())


def check_login(user, hashed_and_salted_password):
	return user.password == hashed_and_salted_password.digest()



# ----- JWT TOKENS BLACKLISTING -----
def _epoch_utc_to_datetime(epoch_utc):
	"""
	Helper function for converting epoch timestamps (as stored in JWTs) into
	python datetime objects (which are easier to use with sqlalchemy).
	"""
	return datetime.fromtimestamp(epoch_utc, tz=timezone.utc)

def add_token(encoded_token, identity_claim):
	#Gives the active user a token
	decoded_token = decode_token(encoded_token)
	jti = decoded_token['jti']
	token_type = decoded_token['type']
	user_identity = decoded_token[identity_claim]
	expires = _epoch_utc_to_datetime(decoded_token['exp'])
	revoked = False
	db_token = TokenBlacklist(
		jti = jti,
		token_type = token_type, 
		user_identity = user_identity,
		revoked = revoked,
		expires = expires
	)
	db.session.add(db_token)
	db.session.commit()    
		

def get_user_tokens(username):
	return TokenBlacklist.query.filter_by(user_identity = username).all()

def revoke_token(token_id, user):
	#revokes expired tokens
	token = TokenBlacklist.query.filter_by(jti = token_id, user_identity = user).first()
	if token:
		token.revoked = True
		db.session.commit()
	else:
		raise Exception("No token found in revoke_token()")

@jwt.token_in_blocklist_loader
def is_token_revoked(jwt_header, decoded_token):
	#checks if a token is revoked
	jti = decoded_token['jti']
	token = TokenBlacklist.query.filter_by(jti = jti).first()
	if token:
		return token.revoked
	else:
		raise Exception("No token found in is_token_revoked()")

	
	