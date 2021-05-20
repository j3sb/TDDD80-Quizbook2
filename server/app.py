from flask import Flask
from flask_sqlalchemy import SQLAlchemy
from flask_jwt_extended import JWTManager


import datetime


app = Flask(__name__)

import os

if 'NAMESPACE' in os.environ and os.environ['NAMESPACE'] == 'heroku':
	db_uri = os.environ['DATABASE_URL']

	# https://help.heroku.com/ZKNTJQSK/why-is-sqlalchemy-1-4-x-not-connecting-to-heroku-postgres
	if db_uri.startswith("postgres://"):
		db_uri = db_uri.replace("postgres://", "postgresql://", 1)

	debug_flag = False
else: # when running locally: use sqlite
	db_path = os.path.join(os.path.dirname(__file__), 'data.db')
	db_uri = 'sqlite:///{}'.format(db_path)
	debug_flag = True

app.config['SQLALCHEMY_DATABASE_URI'] = db_uri
app.config['SQLALCHEMY_TRACK_MODIFICATIONS'] = False
db = SQLAlchemy(app)


app.config['JWT_SECRET_KEY'] = 'super-secret'  # Change this!

app.config['JWT_BLACKLIST_ENABLED'] = True
app.config['JWT_BLACKLIST_TOKEN_CHECKS'] = ['access']
app.config['JWT_ACCESS_TOKEN_EXPIRES'] = datetime.timedelta(weeks = 1)
jwt = JWTManager(app)