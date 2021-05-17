from app import app, db, jwt
from datetime import datetime

"""
user_to_quiz = db.Table('user_to_quiz',
	db.Column(
		'quiz',
		db.Integer,
		db.ForeignKey('Quiz.id')
	),
	
	db.Column(
		'user',
		db.Integer,
		db.ForeignKey('User.id')
	)
)
"""

comment_to_user = db.Table('comment_to_user',
	db.Column(
		'comment',
		db.Integer,
		db.ForeignKey('Comment.id')
	),
	db.Column(
		'user',
		db.Integer,
		db.ForeignKey('User.id')
	)
)


user_to_like = db.Table('user_to_like',
	db.Column(
		'user',
		db.Integer,
		db.ForeignKey('User.id')
	),
	db.Column(
		'quiz',
		db.Integer,
		db.ForeignKey('Quiz.id')
	),
	db.Column(
		'value',
		db.Boolean() # true: liked, false: disliked, no entry: nothing
	)
)


user_to_follow = db.Table('user_to_follow',
	db.Model.metadata,
	db.Column(
		'user',
		db.Integer,
		db.ForeignKey('User.id'),
	),
	db.Column(
		'follow',
		db.Integer,
		db.ForeignKey('User.id'),
	)
)


user_to_friend = db.Table('user_to_friend',
	db.Model.metadata,
	db.Column(
		'user',
		db.Integer,
		db.ForeignKey('User.id')
	),
	db.Column(
		'friend',
		db.Integer,
		db.ForeignKey('User.id')
	)
)


user_to_friend_request = db.Table('user_to_friend_request',
	db.Model.metadata,
	db.Column(
		'user',
		db.Integer,
		db.ForeignKey('User.id'),
	),
	db.Column(
		'friend_request',
		db.Integer,
		db.ForeignKey('User.id'),
	)
)


quiz_to_user = db.Table('quiz_to_user',
	db.Column(
		'user',
		db.Integer,
		db.ForeignKey('User.id')
	),
	
	db.Column(
		'quizzes',
		db.Integer,
		db.ForeignKey('Quiz.id')
	)
)


quiz_to_answer = db.Table('quiz_to_answer',
	db.Column(
		'quiz',
		db.Integer,
		db.ForeignKey('Question.id')
	),
	
	db.Column(
		'answer',
		db.Integer,
		db.ForeignKey('Answer.id')
	)
)


quiz_to_comment = db.Table('quiz_to_comment',
	db.Column(
		'quiz',
		db.Integer,
		db.ForeignKey('Quiz.id')
	),
	db.Column(
		'comment',
		db.Integer,
		db.ForeignKey('Comment.id')
	)
)


quiz_to_question = db.Table('quiz_to_question',
	db.Column(
		'quiz',
		db.Integer,
		db.ForeignKey('Quiz.id')
	),
	
	db.Column(
		'question',
		db.Integer,
		db.ForeignKey('Question.id')
	)
)


class LikedQuiz(db.Model):
	__tablename__ = "LikedQuiz"
	user_id = db.Column(db.Integer, db.ForeignKey('User.id'), primary_key=True)
	quiz_id = db.Column(db.Integer, db.ForeignKey('Quiz.id'), primary_key=True)
	
	quiz = db.relationship("Quiz")
	value = db.Column(db.Boolean, nullable = True)

	def toDict(self):
		return {
			"user_id": self.user_id,
			"quiz_id": self.quiz_id,
			"value": self.value
		}
		

class Comment(db.Model):
	__tablename__ = "Comment"

	id = db.Column(db.Integer, primary_key = True)
	
	author = db.relationship(
		'User',
		secondary=comment_to_user, 
		backref="comments",
		uselist=False,
		lazy = "subquery"
	)
	timestamp = db.Column(db.Integer(), nullable = False)
	comment = db.Column(db.String(), nullable = False)

	def toDict(self):
		return {
			"id": self.id,
			"author_id": self.author.id,
			"timestamp": self.timestamp,
			"comment": self.comment
		}
	
	
class Answer(db.Model):
	__tablename__ = "Answer"

	id = db.Column(db.Integer, primary_key = True)

	answer = db.Column(db.String(), nullable = False)
	isTrue = db.Column(db.Boolean(), nullable = False)

	def toDict(self):
		return {
			"id": self.id,
			"answer": self.answer,
			"isTrue": self.isTrue
		}

class Question(db.Model):
	__tablename__ = "Question"

	id = db.Column(db.Integer, primary_key = True)

	question = db.Column(db.String(), nullable = False)
	questionType = db.Column(db.Integer(), nullable = False) # 0 = 1 choice, 1 = multiple choice, 2 = input answer
	
	answers = db.relationship(
		'Answer',
		secondary=quiz_to_answer, 
		backref="quiz",
		lazy = "subquery"
	)

	def toDict(self):
		return {
			"id": self.id,
			"question": self.question,
			"questionType": self.questionType,
			"answers": [answer.toDict() for answer in self.answers]
		}

class Quiz(db.Model):
	__tablename__ = "Quiz"

	id = db.Column(db.Integer, primary_key = True)
	
	title = db.Column(db.String, nullable = False)

	author = db.relationship(
		'User',
		secondary=quiz_to_user,
		uselist=False,
		back_populates="quizzes",
		lazy = "subquery"
	)

	questions = db.relationship(
		'Question',
		secondary=quiz_to_question,
		lazy = "subquery"
	)
	
	timestamp = db.Column(db.Integer(), nullable = False)
	likes = db.Column(db.Integer(), nullable = False)
	comments = db.relationship(
		'Comment',
		secondary=quiz_to_comment,
		lazy = "subquery"
	)

	def toDict(self):
		return {
			"id": self.id,
			"title": self.title,
			"author_id": self.author.id,
			"questions": [question.toDict() for question in self.questions],
			"timestamp": self.timestamp,
			"likes": self.likes,
			"comments": [comment.toDict() for comment in self.comments]
		}


def to_List_Of_Ids(l):
	temp = []
	for element in l:
		temp.append(element.id)
	return temp
	
	"""
class OtherUser(db.Model):
	__tablename__ = "OtherUser"

	id = db.Column(db.Integer, primary_key = True)
	user = db.relationship('User', foreign_keys='User.id')
"""
class User(db.Model):
	__tablename__ = "User"
	
	id = db.Column(db.Integer, primary_key = True)
	
	username = db.Column(db.String(), nullable = False)
	password = db.Column(db.LargeBinary(), nullable = False)
	salt = db.Column(db.String(), nullable = False)

	quizzes = db.relationship(
		"Quiz",
		secondary=quiz_to_user,
		back_populates="author"
	)

	friend_requests = db.relationship(
		'User',
		secondary=user_to_friend_request,
		primaryjoin = user_to_friend_request.c.user == id,
		secondaryjoin = user_to_friend_request.c.friend_request == id,
		lazy = "subquery"
	)

	friends = db.relationship(
		'User',
		secondary=user_to_friend,
		primaryjoin = user_to_friend.c.user == id,
		secondaryjoin = user_to_friend.c.friend == id,
		lazy = "subquery"
	)
	
	follows = db.relationship(
		'User',
		secondary=user_to_follow,
		primaryjoin = user_to_follow.c.user == id,
		secondaryjoin = user_to_follow.c.follow == id,
		lazy = "subquery"
	)

	likes = db.relationship(
		'LikedQuiz'
	)

	def toDict(self):
		return {
			"id": self.id,
			"username": self.username,
			"quizzes": [quiz.toDict() for quiz in self.quizzes],
			"likes": [like.toDict() for like in self.likes],
			"friends": [friend.id for friend in self.friends],
			"friend_requests": [request.id for request in self.friend_requests],
			"follows": [follow.id for follow in self.follows]
		}

type_to_int = {
	"singleanswer": 0,
	"multianswer": 1,
	"inputanswer": 2
}

class TokenBlacklist(db.Model):
	id = db.Column(db.Integer, primary_key=True)
	jti = db.Column(db.String(36), nullable=False)
	token_type = db.Column(db.String(10), nullable=False)
	user_identity = db.Column(db.String(50), nullable=False)
	revoked = db.Column(db.Boolean, nullable=False)
	expires = db.Column(db.DateTime, nullable=False)

	def toDict(self):
		return {
			'token_id': self.id,
			'jti': self.jti,
			'token_type': self.token_type,
			'user_identity': self.user_identity,
			'revoked': self.revoked,
			'expires': self.expires
		}


def reset_data_base():
	db.drop_all()
	db.create_all()