from database import *

#----------------------Handle User Stuff----------------------#

@server.route('/user/register', methods = ["POST"])
def register_user():
    """Creates a new user with a given user_name if it's available"""
    if request.is_json:
        data = request.json
        test_if_user_exists = User.query.filter_by(name=data["username"]).first()
        if test_if_user_exists is not None: #There is already a user with that name
            return jsonify({'status':'fail','message':'username taken'}), 400
        u = User(name=data["username"], password=data["password"])
        db.session.add(u) #Adds the user to the database
        db.session.commit() #Commits the uppdate to db
        return jsonify({'status': 'success','name': u.name, 'id': u.id})
    

@server.route("/user/login", methods=["POST"])
def login():
    """Method to login to an account"""
    if request.is_json:
        data = request.json
        test_if_user_exists = User.query.filter_by(name=data["username"]).first()
        if test_if_user_exists is None: #There is already a user with that name
            return jsonify({'message': 'no such user or wrong password', 'status': 'fail'}), 400
        if bcrypt.check_password_hash(test_if_user_exists.password, data["password"]):
            u = User.query.filter_by(name = data['username']).first()
            token = create_access_token(identity=test_if_user_exists.name)
            return jsonify({'token': token, 'status': 'success', 'name': u.name, 'id': u.id}), 200
        else:
            return jsonify({'message': 'no such user or wrong password', 'status': 'fail'}), 400

@server.route("/user/logout", methods = ['POST'])
@jwt_required()
def logout():
    """Method to logout from account"""
    jti = get_jwt()['jti']
    T = InactiveTokens(token=jti)
    db.session.add(T)
    db.session.commit()
    return jsonify({'message':'logged out', 'status': 'success'}), 200

@server.route("/user/<name>")
def getUser(name):
    """Method to get current user ID"""
    user = db.session.query(User).filter_by(name=name).first()
    if user is not None:
        return jsonify({"userid": user.id})
    else:
        return jsonify("No user found")

#----------------------Handle Tokens----------------------#
@jwt.token_in_blocklist_loader
def check_if_token_is_revoked(jwt_header,jwt_payload:dict):
    """Method to check if a token is valid"""
    jti = jwt_payload['jti']
    exists = db.session.query(InactiveTokens.token).filter_by(token=jti).first() is not None
    return exists

#----------------------Handle Post Stuff----------------------#

@server.route("/post/image", methods = ["POST"])
def post_picture():
    """Method to post pictures in the app"""
    if request.is_json:
        data = request.json
        picture = Content(posted_by = data['posted_by'], media = data["picture"], caption = data["caption"], location = data["location"])
        test_if_user_exists = User.query.filter_by(name=data["posted_by"]).first()
        if test_if_user_exists is None: #There is no user with that name
            return jsonify({'message': 'no such user', 'status': 'fail'}), 400
        else:
            db.session.add(picture)
            db.session.commit()
            return jsonify({"status":"success"}), 200
    else:
        return jsonify({"message": "Faulty data"}), 400


#----------------------Handle Likes Stuff----------------------#

@server.route("/post/<int:Post_ID>/like/<int:User_ID>", methods=["POST"])
#@jwt_required()  # Check if token is valid
def like_content(Post_ID, User_ID):
    """Method to like content"""
    post = db.session.get(Content, Post_ID)
    user = db.session.get(User, User_ID)

    if not (post and user):  #Check if both post and user exist 
        return jsonify({'message': 'No such user or no such post', 'status': 'fail'}), 400
    
    elif post in user.liked_posts:  #Check if the user has already liked the post
        user.liked_posts.remove(post) #Removes the like
        db.session.commit()
        return jsonify({'status': 'success'}), 200 
    
    else:
        user.liked_posts.append(post)  #Add the user to the liked_posts relationship
        db.session.commit()
        return jsonify({'status': 'success'}), 200
    
@server.route("/post/like/<UserID>/getall")
def get_likes(UserID):
    """Method to return all liked posts by a user"""
    likes = db.session.query(LikedBy).filter_by(user_id = UserID).all()
    likes_list = []
    for like in likes:
        print(like)
        likes_list.append(like.post_id)     
    print(likes_list)
    return likes_list

#----------------------Handle Comments Stuff----------------------#

@server.route("/post/comment", methods = ["POST"])
def post_comment():
    """Method to post comments"""
    if request.is_json:
        data = request.json
        comment = Comment(post_id = data['post_id'], comment = data['comment'], user_id = data['user_id'])
        test_if_user_exists = User.query.filter_by(id=data["user_id"]).first()
        test_if_post_exists = Content.query.filter_by(id=data["post_id"]).first()
        if test_if_user_exists is None or test_if_post_exists is None: #There is either no such user or no such post
            return jsonify({'message': 'no such user or no such post', 'status': 'fail'}), 400
        else:
            db.session.add(comment)
            db.session.commit()
            return jsonify({"status":"success"}), 200
    else:
        return jsonify({"message": "Faulty data"}), 400

@server.route("/post/<int:Post_ID>/get/comments", methods = ["GET"])
def get_comments(Post_ID):
    """Method for getting comments of a specific post"""
    test_if_post_exists = db.session.query(Content).filter_by(id=Post_ID).first()
    if test_if_post_exists is None: #There is no such post
        return jsonify({'message': 'no such post', 'status': 'fail'}), 400
    else:
        all_comments = db.session.query(Comment).filter_by(post_id=Post_ID).all()
        serialized_comments = [{'id': comment.id, 'comment': comment.comment, 'user_id': db.session.query(User).filter_by(id=comment.user_id).first().name, 'time_stamp' : comment.time_stamp} for comment in all_comments]
        print("COMMENTS: ", serialized_comments)
        return jsonify({'status' : 'success', 'Comments' : serialized_comments})


#----------------------Handle Getting Posts----------------------#

@server.route("/posts/getall/<int:User_ID>", methods = ["GET"])
def get_all_posts(User_ID):
    """A method that returns all the posts of a user and all the info about them"""
    all_posts = []
    user = db.session.get(User, User_ID) #Get the user
    all_content = db.session.query(Content).order_by(Content.posted_at.desc()).all() #Gets all the content

    for post in all_content: 
        if post.posted_by in [friend.name for friend in user.friends]: #Filters only the content that is posted by a friend 
            post_data = {
                'id' : post.id,
                'name' : post.posted_by,
                'media' : post.media,
                'caption' : post.caption,
                'location' : post.location,
                'posted_at' : post.posted_at,
            }
            print('Post data: ', post_data)
            all_posts.append(post_data)
    return jsonify({'status' : 'success', 'posts' : all_posts}), 200


# #----------------------Handle Social Stuff----------------------#

@server.route("/user/<int:User_ID1>/becomefriends/<int:User_ID2>", methods = ["POST"])
def become_friends(User_ID1, User_ID2):
    """Method to add friends"""
    user1 = db.session.get(User, User_ID1)
    user2 = db.session.get(User, User_ID2)

    #Check if both post and user exist, also you can't befriend yourself
    if (not user1 and user2) or (user1 == user2):
        return jsonify({'message': 'No such users or the same user', 'status': 'fail'}), 400
    
    elif user2 in user1.friends:  #Check if the user is already a friend
        user1.friends.remove(user2) #End the friendship
        db.session.commit()
        return jsonify({'status': 'success'}), 200 
    else:
        user1.friends.append(user2)  #Add the user to the friends relationship
        db.session.commit()
        return jsonify({'status': 'success'}), 200

#----------------------Db Reset----------------------#

# @server.route("/reset", methods = ["POST", "GET", "DELETE"])
# def reset():
#     db.drop_all()
#     db.session.commit()
    
#     db.create_all()
#     return '', 200

#----------------------Run server stuff----------------------#


if __name__ == '__main__':
    with server.app_context():
        db.create_all()
        server.run(debug=True)

        