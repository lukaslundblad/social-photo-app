
# from server import *
import os
from datetime import timedelta
from sqlalchemy import select, update, insert, DateTime
from sqlalchemy.sql import text
from sqlalchemy import desc
from flask_bcrypt import Bcrypt
from flask_jwt_extended import JWTManager
from flask_jwt_extended import get_jwt
from flask_sqlalchemy import SQLAlchemy
from flask_jwt_extended import create_access_token
from flask_jwt_extended import get_jwt_identity
from flask_jwt_extended import jwt_required
from flask import Flask, request, jsonify
from sqlalchemy import Text

#----------------------Setup stuff for the DB ----------------------#


server = Flask(__name__)

if "AZURE_POSTGRESQL_CONNECTIONSTRING" in os.environ:
    conn = os.environ["AZURE_POSTGRESQL_CONNECTIONSTRING"]
    values = dict(x.split("=") for x in conn.split(' '))
    user = values['user']
    host = values['host']
    database = values['dbname']
    password = values['password']
    db_uri = f'postgresql+psycopg2://{user}:{password}@{host}/{database}'
    server.config['SQLALCHEMY_DATABASE_URI'] = db_uri
else: # when running locally: use sqlite
    server.config['SQLALCHEMY_DATABASE_URI'] = 'sqlite:///./our.db'
    server.config['JWT_SECRET_KEY'] = os.environ.get("JWT_SECRET_KEY", "dev-only-change-me")
    server.config["JWT_ACCESS_TOKEN_EXPIRES"] = timedelta(hours=1)
    bcrypt = Bcrypt(server)
    jwt = JWTManager(server)
    # JWT_blocklist = [] #Not neccissary, we handle this with DB

db = SQLAlchemy(server)

#----------------------User class ----------------------#


class User(db.Model):
    __tablename__ = 'User'
    id = db.Column(db.Integer, primary_key = True) #primary_key = True makes every id unique
    name = db.Column(db.String, unique = True) #Doesn't allow multiple users of the same name
    created_at = db.Column(db.DateTime, server_default=text('CURRENT_TIMESTAMP'))
    password = db.Column(db.String(200), nullable=False)
    content = db.relationship("Content", backref = "user", cascade = "all, delete, delete-orphan")
    
    #One to many, (pekar på klassen, secondary = pekar på tabbellen, back_populates = pekar på namnet i andra klassen)
    liked_posts = db.relationship("Content", secondary = "LikedBy", back_populates = "liked_by", lazy = True) #One to many relationship
    tagged_posts = db.relationship("Content", secondary = "TaggedUsers", back_populates = "tagged_users", lazy = True) #One to many relationship
    
    #Friends relationship
    friends = db.relationship("User", secondary="Friends", primaryjoin="Friends.c.user_id1 == User.id",
                          secondaryjoin="Friends.c.user_id2 == User.id", backref="related_users") 
    
    def __init__(self, name, password):
        self.name = name
        self.password = bcrypt.generate_password_hash(password).decode('utf-8')

#----------------------Posts class ----------------------#


class Content(db.Model):
    __tablename__ = "Content"
    id = db.Column(db.Integer, primary_key = True)
    posted_by = db.Column(db.Integer, db.ForeignKey('User.id'), nullable=False) # posted_by = user_id
    media = db.Column(db.String) #Probably will change to some other type
    caption = db.Column(db.String(140))
    location = db.Column(db.String)
    posted_at = db.Column(db.DateTime, server_default=text('CURRENT_TIMESTAMP'))
    
    #One to many, (pekar på klassen, secondary = pekar på tabbellen, back_populates = pekar på namnet i andra klassen)
    liked_by = db.relationship("User", secondary = "LikedBy", back_populates = "liked_posts", lazy = True) #One to many relationship
    tagged_users = db.relationship("User", secondary = "TaggedUsers", back_populates = "tagged_posts", lazy = True) #One to many relationship
    
#----------------------Commments on posts----------------------#

class Comment(db.Model):
    __tablename__ = "Comment"
    id = db.Column(db.Integer, primary_key = True)
    post_id = db.Column(db.Integer, db.ForeignKey('Content.id'), nullable = False)
    comment = db.Column(db.String(140))
    user_id = db.Column(db.Integer, db.ForeignKey('User.id'), nullable = False)
    time_stamp = db.Column(db.DateTime, server_default = text("CURRENT_TIMESTAMP"))

    def __init__(self, post_id, comment, user_id):
        self.post_id = post_id
        self.comment = comment
        self.user_id = user_id

LikedBy = db.Table(
    "LikedBy",
    db.Column("user_id", db.Integer, db.ForeignKey("User.id")),
    db.Column("post_id", db.Integer, db.ForeignKey("Content.id"))
)

TaggedUsers = db.Table(
    "TaggedUsers",
    db.Column("user_id", db.Integer, db.ForeignKey("User.id")),
    db.Column("post_id", db.Integer, db.ForeignKey("Content.id"))
)

#----------------------Friend table ----------------------#

Friends = db.Table(
    "Friends",
    db.Column("user_id1", db.Integer, db.ForeignKey("User.id")),
    db.Column("user_id2", db.Integer, db.ForeignKey("User.id"))
)

#----------------------Inactive tokens----------------------#

class InactiveTokens(db.Model):
    __tablename__ = "InactiveTokens"
    id = db.Column(db.Integer, primary_key = True)
    token = db.Column(db.String, unique = True, nullable=False)