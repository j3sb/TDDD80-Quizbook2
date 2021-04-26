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
	return Comment.query.filter(Comment.id == cID).first()

def add_comment(new_comment, user_id):
	comment = Comment(comment = new_comment, timestamp = datetime.now())
	comment.userid.append(user_id)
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
	user = User(username = name, password = hash, salt = hashSalt)
	db.session.add(user)
	db.session.commit()
	return user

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
	if user_exist(username):
		return False
	else:
		hashpass, salt = hash_password(password)
		user = add_user(username, hashpass.digest(), salt)
		return user


def login(username, password):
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
	token = TokenBlacklist.query.filter_by(jti = token_id, user_identity = user).first()
	if token:
		token.revoked = True
		db.session.commit()
	else:
		raise Exception("No token found in revoke_token()")

@jwt.token_in_blocklist_loader
def is_token_revoked(jwt_header, decoded_token):
	jti = decoded_token['jti']
	token = TokenBlacklist.query.filter_by(jti = jti).first()
	if token:
		return token.revoked
	else:
		raise Exception("No token found in is_token_revoked()")

	
	