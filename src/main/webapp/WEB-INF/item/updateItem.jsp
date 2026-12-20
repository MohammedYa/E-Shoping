<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<%@ page import="items.model.Item" %>

<%
    Item item = (Item) request.getAttribute("item");
boolean itemExist=false;
if(item!=null){
	itemExist=true;
}
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Update Item</title>

<style>
* {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
    font-family: 'Segoe UI', sans-serif;
}

body {
    background: #f4f6fb;
    min-height: 100vh;
    display: flex;
    justify-content: center;
    align-items: center;
    padding: 25px;
}

.form-container {
    background: white;
    width: 100%;
    max-width: 500px;
    padding: 35px;
    border-radius: 16px;
    box-shadow: 0 8px 30px rgba(0,0,0,0.06);
}

.form-header {
    margin-bottom: 30px;
}

.form-header h1 {
    color: #202b46;
    font-size: 26px;
    margin-bottom: 8px;
}

.form-header p {
    color: #888;
    font-size: 14px;
}

.form-group {
    margin-bottom: 22px;
}

label {
    display: block;
    color: #39445c;
    font-size: 14px;
    font-weight: 600;
    margin-bottom: 9px;
}

input {
    width: 100%;
    padding: 13px 14px;
    border: 1px solid #dfe3ed;
    border-radius: 9px;
    outline: none;
    font-size: 14px;
    transition: 0.2s;
}

input:focus {
    border-color: #4169e1;
    box-shadow: 0 0 0 3px rgba(65,105,225,0.1);
}

input:disabled {
    background: #f4f6fb;
    color: #888;
    cursor: not-allowed;
}

.form-actions {
    display: flex;
    gap: 12px;
    margin-top: 30px;
}

button, .cancel-btn {
    flex: 1;
    padding: 13px;
    border: none;
    border-radius: 9px;
    font-size: 14px;
    font-weight: 600;
    cursor: pointer;
    text-align: center;
    text-decoration: none;
}

.update-btn {
    background: #4169e1;
    color: white;
}

.update-btn:hover {
    background: #3154c5;
}

.cancel-btn {
    background: #edf0f5;
    color: #555;
}

.item-id {
    color: #888;
    font-size: 12px;
    margin-top: 8px;
}
</style>
</head>

<body>

<div class="form-container">

    <div class="form-header">
        <h1>Update Item</h1>
        <p>Modify the product information below</p>
    </div>

    <form action="<%= request.getContextPath() %>/ItemController//updateItem"
          method="post">

        <div class="form-group">
            <label for="id">Item ID</label>
            <input type="text"
                   id="id"
                   name="itemId"
                   value="27"
                   disabled>
        </div>

        <div class="form-group">
            <label for="name">Item Name</label>
            <input type="text"
                   id="name"
                   name="name"
                    value="<%= item.getName() %>"
                   placeholder="Enter item name"
                   required>
        </div>

        <div class="form-group">
            <label for="price">Price ($)</label>
            <input type="number"
                   id="price"
                   name="price"
                   value="<%= item.getPrice()%>"
                   min="0.01"
                   step="0.01"
                   required>
        </div>

        <div class="form-group">
            <label for="quantity">Available Quantity</label>
            <input type="number"
                   id="quantity"
                   name="totalNumber"
                   value="<%= item.getTotalNumber()%>"
                   min="0"
                   step="1"
                   required>
        </div>
        <input type="hidden" name="action" value="updateItem">

        <input type="hidden" name="itemId" value="<%= item.getId() %>">
        
        <div class="form-actions">

            <button type="submit" class="update-btn">
                Save Changes
            </button>

            <a href="showItems" class="cancel-btn">
                Cancel
            </a>

        </div>

    </form>

</div>

</body>
</html>
