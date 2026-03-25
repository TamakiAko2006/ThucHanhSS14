create database banking;
use banking;
-- tạo bảng
create table Accounts (
                          accountid varchar(10) primary key,
                          fullname varchar(50),
                          balance decimal(18,2)
);

-- insert dữ liệu mẫu
insert into accounts values
                         ('ACC01', 'Nguyen Van A', 5000),
                         ('ACC02', 'Tran Thi B', 2000);

-- tạo stored procedure
delimiter //

create procedure sp_updatebalance(
    in p_id varchar(10),
    in p_amount decimal(18,2)
)
begin
    update accounts
    set balance = balance + p_amount
    where accountid = p_id;
end //

delimiter ;