from app import app, db, jwt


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


class Comment(db.Model):
	__tablename__ = "Comment"

	id = db.Column(db.Integer, primary_key = True)
	
	author = db.relationship(
		'User',
		secondary=comment_to_user, 
		backref="comments",
		lazy = "subquery"
	)
	timestamp = db.Column(db.DateTime, nullable = False)
	comment = db.Column(db.String(), nullable = False)
	
	
class Answer(db.Model):
	__tablename__ = "Answer"

	id = db.Column(db.Integer, primary_key = True)

	answer = db.Column(db.String(), nullable = False)
	isTrue = db.Column(db.Boolean(), nullable = False)

class Question(db.Model):
	__tablename__ = "Question"

	id = db.Column(db.Integer, primary_key = True)

	question = db.Column(db.String(), nullable = False)
	question_type = db.Column(db.Integer(), nullable = False) # 0 = 1 choice, 1 = multiple choice, 2 = input answer
	
	answer = db.relationship(
		'Answer',
		secondary=quiz_to_answer, 
		backref="quiz",
		lazy = "subquery"
	)

class Quiz(db.Model):
	__tablename__ = "Quiz"

	id = db.Column(db.Integer, primary_key = True)

	question = db.relationship(
		'Question',
		secondary=quiz_to_question, 
		backref="quiz",
		lazy = "subquery"
	)
	
	timestamp = db.Column(db.DateTime(), nullable = False)
	likes = db.Column(db.Integer(), nullable = False)
	comment = db.relationship(
		'Comment',
		secondary=quiz_to_comment, 
		backref="quiz",
		lazy = "subquery"
	)

	def toDict(self):
		return {
			"id": self.id,
			"answer": to_List_Of_Ids(self.answer),
			"comments": to_List_Of_Ids(self.comment)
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

	friends = db.relationship(
		'User',
		secondary=user_to_friend,
		foreign_keys='User.id',
		primaryjoin = user_to_friend.c.user == id,
		secondaryjoin = user_to_friend.c.friend == id,
		lazy = "subquery"
	)
	
	follows = db.relationship(
		'User',
		secondary=user_to_follow,
		foreign_keys='User.id',
		primaryjoin = user_to_follow.c.user == id,
		secondaryjoin = user_to_follow.c.follow == id,
		lazy = "subquery"
	)

	liked = db.relationship(
		'Quiz',
		secondary=user_to_like,
		lazy = "subquery"
	)
	
	quizzes = db.relationship(
		'Quiz',
		secondary=user_to_quiz, 
		backref="author",
		lazy = "subquery"
	)
	
	def toDict(self):
		return {
			"id": self.id,
			"username": self.username,
			"password": self.password,
			"username": self.salt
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