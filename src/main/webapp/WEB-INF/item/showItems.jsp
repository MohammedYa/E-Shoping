
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<%@ page import="items.model.Item" %>
<%@ page import="java.util.List" %>

<%
 List<Item> items = (List<Item>) request.getAttribute("items");

%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Items Management</title>

<style>
* {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
    font-family: 'Segoe UI', sans-serif;
}

body {
    background: #f4f6fb;
    padding: 40px 6%;
    color: #202b46;
}

.container {
    max-width: 1200px;
    margin: auto;
}

.header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 30px;
}

.header h1 {
    font-size: 28px;
}

.header p {
    color: #888;
    margin-top: 6px;
}
.empty-state {
    background: white;
    border-radius: 14px;
    padding: 65px 25px;
    text-align: center;
    box-shadow: 0 5px 25px rgba(0,0,0,0.04);
}

.empty-icon {
    font-size: 55px;
    margin-bottom: 20px;
}

.empty-state h2 {
    color: #202b46;
    font-size: 23px;
    margin-bottom: 12px;
}

.empty-state p {
    color: #888;
    font-size: 14px;
    margin-bottom: 25px;
    line-height: 1.7;
}

.empty-state .add-btn {
    display: inline-block;
}
.table-container {
    background: white;
    border-radius: 14px;
    padding: 25px;
    box-shadow: 0 5px 25px rgba(0,0,0,0.04);
    overflow-x: auto;
}

table {
    width: 100%;
    border-collapse: collapse;
    text-align: left;
}

thead {
    background: #f7f8fc;
}

th {
    color: #777;
    font-size: 13px;
    font-weight: 600;
    padding: 17px 15px;
}

td {
    padding: 18px 15px;
    border-bottom: 1px solid #eee;
    font-size: 14px;
}

tbody tr:hover {
    background: #fafbff;
}

.item-name {
    font-weight: 600;
    color: #202b46;
}

.item-id {
    color: #888;
}

.price {
    color: #4169e1;
    font-weight: 700;
}

.status {
    display: inline-block;
    padding: 6px 12px;
    border-radius: 20px;
    font-size: 12px;
    font-weight: 600;
}

.available {
    background: #e6f7ef;
    color: #15945b;
}

.out-stock {
    background: #ffe9e9;
    color: #d64545;
}

.actions {
    display: flex;
    gap: 8px;
}

.btn {
    border: none;
    padding: 8px 13px;
    border-radius: 7px;
    cursor: pointer;
    font-size: 12px;
    font-weight: 600;
    text-decoration: none;
}

.edit-btn {
    background: #edf2ff;
    color: #4169e1;
}

.delete-btn {
    background: #ffecec;
    color: #d64545;
}

.add-btn {
    background: #4169e1;
    color: white;
    padding: 12px 20px;
    border-radius: 9px;
    text-decoration: none;
    font-weight: 600;
    display: inline-block;
}

.add-btn:hover {
    background: #3154c5;
}

.empty {
    text-align: center;
    padding: 35px;
    color: #999;
}

.footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-top: 25px;
    padding: 15px 5px;
    color: #888;
    font-size: 13px;
}

@media(max-width: 700px) {
    body {
        padding: 20px 12px;
    }

    .header {
        align-items: flex-start;
        gap: 15px;
        flex-direction: column;
    }

    .footer {
        flex-direction: column;
        gap: 15px;
    }
}
</style>
</head>

<body>

<div class="container">

    <!-- Header -->
    <div class="header">
        <div>
            <h1>Items Management</h1>
            <p>Manage your store products and inventory</p>
        </div>
    </div>

    <!-- Items Table -->
    <div class="table-container">

        <table>

            <thead>
                <tr>
                    <th>ITEM ID</th>
                    <th>ITEM NAME</th>
                    <th>PRICE</th>
                    <th>QUANTITY</th>
                    <th>STATUS</th>
                    <th>ACTIONS</th>
                </tr>
            </thead>

            <tbody>

            <%
                if (items != null && !items.isEmpty()) {
                    for (Item item : items) {
            %>

                <tr>

                    <td class="item-id">
                        #<%= item.getId() %>
                    </td>

                    <td class="item-name">
                        <%= item.getName() %>
                    </td>

                    <td class="price">
                        $<%= item.getPrice() %>
                    </td>

                    <td>
                        <%= item.getTotalNumber() %>
                    </td>

                    <td>
                        <span class="status <%= item.getTotalNumber() > 0 ? "available" : "out-stock" %>">
                            <%= item.getTotalNumber() > 0 ? "Available" : "Out of Stock" %>
                        </span>
                    </td>

                    <td>
                        <div class="actions">
						
						<a class="btn edit-btn"
						 href="${pageContext.request.contextPath}/ItemController/showItem?itemId=<%= item.getId() %>">
						    Edit
						</a>
					
					<form action="${pageContext.request.contextPath}/ItemController/deleteItem"
						method="post"
						onsubmit="return confirm('Are you sure?')">
						
						<input type="hidden"
						       name="itemId"
						       value="<%= item.getId() %>">
						
						<button type="submit" class="btn delete-btn">
						    Delete
						</button>

					</form>

                        </div>
                    </td>

                </tr>

            <%
                    }
                } else {
            %>

                 <!-- Empty State -->
    <div class="empty-state">

        <div class="empty-icon">📦</div>

        <h2>No Items Available</h2>

        <p>
            Your inventory is currently empty.<br>
            Start adding products to manage your store.
        </p>

        <a href="${pageContext.request.contextPath}/ItemController/addItem"
           class="add-btn">
            + Add Your First Item
        </a>
            <%
                }
            %>

            </tbody>

        </table>

    </div>

    <!-- Footer -->
    <div class="footer">

        <span>
            Total Items: <%= items != null ? items.size() : 0 %>
        </span>

        <a href="${pageContext.request.contextPath}/ItemController/addItem" class="add-btn">
            + Add New Item
        </a>

    </div>

</div>

</body>
</html>
