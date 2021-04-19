#!/bin/python3

from db import db

db.drop_all()
db.create_all()